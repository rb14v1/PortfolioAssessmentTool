#!/bin/bash

get_version_parts() {

  if [[ ! -e .goal-version ]]; then
    echo "Error: .goal-version file not found."
    exit 1
  fi

  goal_version=$(cat .goal-version)   

  # Use regex to extract parts
  if [[ "$goal_version" =~ ^([0-9]+)\.([0-9]+)\.([0-9]+)(-.+)?$ ]]; then
    major="${BASH_REMATCH[1]}"
    minor="${BASH_REMATCH[2]}"
    patch="${BASH_REMATCH[3]}"
    pre_release="${BASH_REMATCH[4]}"
    
    version_parts+=("$major")
    version_parts+=("$minor")
    version_parts+=("$patch")
    
    if [[ -n $pre_release ]]; then
      version_parts+=("${pre_release:1}") # Remove the leading '-'
    else
      version_parts+=("")
    fi
  else
    echo "Error: Invalid version format."
    exit 1
  fi

  # Return the array
  echo "${version_parts[@]}"
}

set_tag(){
    local new_tag="$1"
    local is_lightweight="${2:-false}"

    # Check if the tag already exists on the host
    if git rev-parse -q --verify "$new_tag" &> /dev/null; then
       echo "Tag '$new_tag' already exists. Deleting existing tag."
       if ! git tag -d "$new_tag"; then
           echo "Error: Failed to delete existing tag '$new_tag'."
           exit 1
       fi
    fi    
    
    # Determine the tag type based on the boolean parameter
    if [[ "$is_lightweight" == true ]]; then
        echo "Creating a lightweight tag: '$new_tag'"
        if ! git tag "$new_tag"; then
            echo "Error: Failed to create lightweight tag '$new_tag'."
            exit 1
        fi
    else
        echo "Creating an annotated tag: '$new_tag'"
        if ! git tag -a "$new_tag" HEAD -m "version ${new_tag}"; then
            echo "Error: Failed to create annotated tag '$new_tag'."
            exit 1
        fi
    fi
    
    # Check if the tag already exists on the remote
    if git ls-remote --exit-code --tags origin "refs/tags/$new_tag"; then
      echo "Tag '$new_tag' already exists on the remote. Deleting remote tag."
      if ! git push --delete origin "$new_tag"; then
            echo "Error: Failed to delete remote tag '$new_tag'."
            exit 1
        fi
    fi

    if ! git push origin "$new_tag"; then
        echo "Error: Failed to push tag '$new_tag' to the remote."
        exit 1
    fi  
}

commit_new_goal_version(){
  local new_goal_version="$1"
  
  echo "$new_goal_version" > .goal-version
  git add .goal-version  
  git commit -m "ci: Update goal version to $new_goal_version"
  
  if ! git push origin HEAD:$CI_COMMIT_BRANCH -o ci.skip; then
    if [[ "$(git push 2>&1)" == *"![rejected] HEAD ->"* ]]; then
      echo "Warning: Push rejected, $CI_COMMIT_BRANCH has already moved ahead."
    else
      echo "Warning: Unable to push changes, you may retry or update the goal version manually."      
    fi    
  fi
  
}