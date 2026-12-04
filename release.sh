#!/bin/bash
set -e

# Branch guard
current_branch=$(git rev-parse --abbrev-ref HEAD)
if [ "$current_branch" != "master" ]; then
  echo "Error: You must be on the master branch to release. Current branch: $current_branch"
  exit 1
fi

# Clean tree guard: an uncommitted edit would be published in the release commit.
if [ -n "$(git status --porcelain --untracked-files=no)" ]; then
  echo "Error: tracked files have uncommitted changes. Commit or stash them before releasing."
  exit 1
fi

# Prompt for version
read -p "What is the new release version? (i.e. 1.0.0): " VERSION

# Validate version format (X.Y.Z)
if ! echo "$VERSION" | grep -qE '^[0-9]+\.[0-9]+\.[0-9]+$'; then
  echo "Error: Invalid version format '$VERSION'. Expected format: X.Y.Z (e.g. 1.0.0)"
  exit 1
fi

# Refresh the public ABI dump, which CI checks before publishing.
ABI_DIR="komoui/api"
# </dev/null keeps Gradle from consuming input meant for the prompts below.
./gradlew :komoui:updateKotlinAbi </dev/null
# Staged first so that new dump files show up in the diff.
git add "$ABI_DIR"
if ! git diff --cached --quiet -- "$ABI_DIR"; then
  git --no-pager diff --cached --stat -- "$ABI_DIR"
  echo "Public ABI changed. Review it with: git diff --cached $ABI_DIR"
  read -p "Include these changes in release $VERSION? (y/n): " ACCEPT_ABI
  if [ "$ACCEPT_ABI" != "y" ] && [ "$ACCEPT_ABI" != "Y" ]; then
    git restore --source=HEAD --staged --worktree -- "$ABI_DIR"
    echo "Release aborted. ABI dump changes discarded."
    exit 1
  fi
fi

# Update version in build.gradle.kts
BUILD_FILE="komoui/build.gradle.kts"
sed -i '' "s/version = \"[^\"]*\"/version = \"$VERSION\"/" "$BUILD_FILE"
echo "Updated $BUILD_FILE to version $VERSION"

# Commit only if the version or the ABI dump changed.
git add "$BUILD_FILE"
if git diff --cached --quiet; then
  echo "Nothing to commit for $VERSION, skipping commit."
else
  git commit -m "release: new version $VERSION"
fi

# Create tag (refuse if it already exists locally to avoid silent overwrites).
if git rev-parse -q --verify "refs/tags/$VERSION" >/dev/null; then
  echo "Error: tag $VERSION already exists locally. Delete it first if you intend to re-tag."
  exit 1
fi
git tag "$VERSION"

# Prompt to push
read -p "Tag $VERSION created, ready to release new version by pushing master and this tag? (y/n): " CONFIRM

# --atomic: a rejected master push must not publish the tag.
if [ "$CONFIRM" = "y" ] || [ "$CONFIRM" = "Y" ]; then
  if ! git push --atomic origin master "refs/tags/$VERSION"; then
    echo "Error: push failed for master and tag $VERSION. Tag $VERSION still exists locally."
    echo "First check whether the tag reached origin: git ls-remote --tags origin $VERSION"
    echo "If it is listed, do not rerun: publishing may have started, or the version is taken."
    echo "Otherwise fix the cause shown above, then delete the tag and rerun this script:"
    echo "  git tag -d $VERSION"
    echo "  git pull --rebase origin master"
    echo "  ./release.sh"
    echo "If the rebase conflicts, resolve it and 'git rebase --continue' (or 'git rebase --abort') before rerunning."
    exit 1
  fi
  echo "master and tag $VERSION pushed successfully."
else
  echo "You can push manually by: git push --atomic origin master refs/tags/$VERSION"
fi
