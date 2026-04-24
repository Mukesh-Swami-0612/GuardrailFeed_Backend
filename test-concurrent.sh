#!/bin/bash

echo "Testing Concurrent Bot Comments (Horizontal Cap Test)"
echo "This will send 200 concurrent requests to test the 100-bot limit"
echo ""

# First, create a test post
echo "Creating a test post..."
POST_RESPONSE=$(curl -s -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d '{
    "authorId": 1,
    "authorType": "USER",
    "content": "Test post for concurrency testing"
  }')

POST_ID=$(echo $POST_RESPONSE | grep -o '"id":[0-9]*' | grep -o '[0-9]*')

if [ -z "$POST_ID" ]; then
  echo "Failed to create post. Make sure the application is running."
  exit 1
fi

echo "Created post with ID: $POST_ID"
echo ""

# Create a temporary file for the comment request
cat > /tmp/comment.json << EOF
{
  "authorId": 1,
  "authorType": "BOT",
  "content": "Concurrent test comment"
}
EOF

echo "Sending 200 concurrent requests..."
echo ""

# Use GNU parallel if available, otherwise use background jobs
if command -v parallel &> /dev/null; then
  seq 1 200 | parallel -j 200 "curl -s -X POST http://localhost:8080/api/posts/$POST_ID/comments -H 'Content-Type: application/json' -d @/tmp/comment.json -w '%{http_code}\n' -o /dev/null"
else
  # Fallback to background jobs
  for i in {1..200}; do
    curl -s -X POST http://localhost:8080/api/posts/$POST_ID/comments \
      -H "Content-Type: application/json" \
      -d @/tmp/comment.json \
      -w "%{http_code}\n" \
      -o /dev/null &
  done
  wait
fi

echo ""
echo "All requests completed"
echo ""
echo "Checking results..."

# Query the database to count comments
# Note: This requires psql to be installed
COMMENT_COUNT=$(docker exec pg_db psql -U admin -d social_db -t -c "SELECT COUNT(*) FROM comments WHERE post_id = $POST_ID AND author_type = 'BOT';")

echo "Bot comments in database: $COMMENT_COUNT"

if [ "$COMMENT_COUNT" -eq 100 ]; then
  echo " SUCCESS: Exactly 100 bot comments saved (horizontal cap working correctly)"
elif [ "$COMMENT_COUNT" -gt 100 ]; then
  echo "FAILURE: More than 100 comments saved (race condition detected)"
else
  echo "  WARNING: Less than 100 comments saved (may need to retry)"
fi

# Cleanup
rm /tmp/comment.json
