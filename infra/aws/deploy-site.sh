#!/usr/bin/env bash
# Publish the site/ folder to the S3 + CloudFront stack created from infra/aws/static-site.yaml.
#
# Usage:  infra/aws/deploy-site.sh <stack-name> [site-dir]
# Needs:  AWS CLI v2 with credentials allowed to write the bucket and create invalidations.
set -euo pipefail

STACK_NAME="${1:?usage: deploy-site.sh <stack-name> [site-dir]}"
SITE_DIR="${2:-site}"

output() {
  aws cloudformation describe-stacks --stack-name "$STACK_NAME" \
    --query "Stacks[0].Outputs[?OutputKey=='$1'].OutputValue" --output text
}

python3 tools/check_site.py "$SITE_DIR"

BUCKET="$(output BucketName)"
DISTRIBUTION_ID="$(output DistributionId)"
SITE_URL="$(output SiteUrl)"

echo "Uploading $SITE_DIR/ to s3://$BUCKET ..."
# HTML is revalidated on every visit; CSS/JS may be cached for a day.
aws s3 sync "$SITE_DIR" "s3://$BUCKET" --delete --exclude "*" --include "*.html" \
  --cache-control "public, max-age=0, must-revalidate"
aws s3 sync "$SITE_DIR" "s3://$BUCKET" --delete --exclude "*.html" \
  --cache-control "public, max-age=86400"

echo "Invalidating CloudFront distribution $DISTRIBUTION_ID ..."
aws cloudfront create-invalidation --distribution-id "$DISTRIBUTION_ID" --paths "/*" \
  --query "Invalidation.Id" --output text

echo "Done: $SITE_URL"
