import { apiClient } from "./client";
import type {
  Check,
  Comment,
  FileDiff,
  PullRequest,
  PullRequestStatus,
  Review,
  ReviewState,
} from "@/types";

export interface PullRequestFileInput {
  filePath: string;
  changeType: "ADDED" | "MODIFIED" | "DELETED" | "RENAMED";
  oldContent?: string;
  newContent?: string;
}

export interface CreatePullRequestPayload {
  pullRequest: {
    title: string;
    description?: string;
    sourceBranch: string;
    targetBranch: string;
  };
  files: PullRequestFileInput[];
}

export const pullRequestApi = {
  list: (repositoryId: number, status?: PullRequestStatus) =>
    apiClient
      .get<PullRequest[]>(`/repositories/${repositoryId}/pulls`, {
        params: status ? { status } : {},
      })
      .then((r) => r.data),

  getByNumber: (repositoryId: number, number: number) =>
    apiClient
      .get<PullRequest>(`/repositories/${repositoryId}/pulls/${number}`)
      .then((r) => r.data),

  create: (repositoryId: number, payload: CreatePullRequestPayload) =>
    apiClient
      .post<PullRequest>(`/repositories/${repositoryId}/pulls`, payload)
      .then((r) => r.data),

  getDiff: (repositoryId: number, number: number) =>
    apiClient
      .get<FileDiff[]>(`/repositories/${repositoryId}/pulls/${number}/diff`)
      .then((r) => r.data),

  merge: (repositoryId: number, number: number) =>
    apiClient
      .post(`/repositories/${repositoryId}/pulls/${number}/merge`)
      .then((r) => r.data),

  close: (repositoryId: number, number: number) =>
    apiClient
      .post<PullRequest>(`/repositories/${repositoryId}/pulls/${number}/close`)
      .then((r) => r.data),
};

export const reviewApi = {
  list: (pullRequestId: number) =>
    apiClient.get<Review[]>(`/pulls/${pullRequestId}/reviews`).then((r) => r.data),

  submit: (pullRequestId: number, state: ReviewState, summary?: string) =>
    apiClient
      .post<Review>(`/pulls/${pullRequestId}/reviews`, { state, summary })
      .then((r) => r.data),
};

export const commentApi = {
  list: (pullRequestId: number) =>
    apiClient.get<Comment[]>(`/pulls/${pullRequestId}/comments`).then((r) => r.data),

  create: (
    pullRequestId: number,
    body: string,
    filePath?: string,
    lineNumber?: number,
    threadId?: number
  ) =>
    apiClient
      .post<Comment>(`/pulls/${pullRequestId}/comments`, {
        body,
        filePath,
        lineNumber,
        threadId,
      })
      .then((r) => r.data),

  resolve: (pullRequestId: number, commentId: number) =>
    apiClient
      .patch<Comment>(`/pulls/${pullRequestId}/comments/${commentId}/resolve`)
      .then((r) => r.data),
};

export const checkApi = {
  list: (pullRequestId: number) =>
    apiClient.get<Check[]>(`/pulls/${pullRequestId}/checks`).then((r) => r.data),
};
