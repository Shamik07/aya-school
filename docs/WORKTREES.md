# Worktrees

- Create new worktrees in `~/Work/_worktrees/aya-<name>`, never next to `~/Work/Aya`.
- One worktree per active branch. Remove it once the branch is merged: `git worktree remove <path> && git worktree prune`.
- Keep the primary checkout (`~/Work/Aya`) for reading and fast-forward merges only.
- Before deleting an unmerged branch, tag it (`archive/<date>/<name>`) and bundle the tags.
