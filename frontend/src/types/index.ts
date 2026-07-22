export interface UserSummary {
  id: number;
  username: string;
  avatarUrl: string | null;
}

export type RepositoryVisibility = "PUBLIC" | "PRIVATE";

export interface Repository {
  id: number;
  name: string;
  description: string | null;
  visibility: RepositoryVisibility;
  defaultBranch: string;
  owner: UserSummary;
  createdAt: string;
  starCount: number;
  topics: string | null;
}

export interface Branch {
  id: number;
  name: string;
  headCommitSha: string | null;
}

export type PullRequestStatus = "OPEN" | "CLOSED" | "MERGED";

export interface PullRequest {
  id: number;
  number: number;
  title: string;
  description: string | null;
  author: UserSummary;
  sourceBranch: string;
  targetBranch: string;
  status: PullRequestStatus;
  requiredApprovals: number;
  createdAt: string;
  updatedAt: string;
  mergedAt: string | null;
}

export type ReviewState = "APPROVED" | "CHANGES_REQUESTED" | "COMMENTED";

export interface Review {
  id: number;
  reviewer: UserSummary;
  state: ReviewState;
  summary: string | null;
  submittedAt: string;
}

export interface Comment {
  id: number;
  filePath: string | null;
  lineNumber: number | null;
  threadId: number | null;
  author: UserSummary;
  body: string;
  isResolved: boolean;
  createdAt: string;
}

export type CheckStatus = "PENDING" | "SUCCESS" | "FAILURE";

export interface Check {
  id: number;
  name: string;
  status: CheckStatus;
  detailsUrl: string | null;
  startedAt: string;
  completedAt: string | null;
}

export type DiffLineType = "CONTEXT" | "ADDED" | "REMOVED";

export interface DiffLine {
  type: DiffLineType;
  oldLineNo: number | null;
  newLineNo: number | null;
  content: string;
  highlightedHtml: string;
}

export interface FileDiff {
  filePath: string;
  changeType: string;
  additions: number;
  deletions: number;
  lines: DiffLine[];
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  user: UserSummary;
}

export interface FileTreeEntry {
  id: number | null;
  path: string;
  name: string;
  type: "file" | "dir";
  size: number;
  commitMessage: string | null;
  committedAt: string | null;
}

export interface FileContent {
  id: number;
  path: string;
  name: string;
  content: string;
  size: number;
  branch: string;
  commitMessage: string;
  committedBy: string | null;
  committedAt: string;
}

export interface CollaboratorEntry {
  id: number;
  user: UserSummary;
  role: "OWNER" | "CONTRIBUTOR" | "VIEWER";
}
