import { apiClient } from "./client";
import type { Branch, Repository, RepositoryVisibility } from "@/types";

export interface CreateRepositoryPayload {
  name: string;
  description?: string;
  visibility: RepositoryVisibility;
}

export interface CreateBranchPayload {
  name: string;
  fromBranch?: string;
}

export interface UpsertFilePayload {
  path: string;
  content: string;
  commitMessage: string;
  branch?: string;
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
  user: { id: number; username: string; avatarUrl: string | null };
  role: "OWNER" | "CONTRIBUTOR" | "VIEWER";
}

export const repositoryApi = {
  list: (owner?: string) =>
    apiClient
      .get<Repository[]>("/repositories", { params: owner ? { owner } : {} })
      .then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Repository>(`/repositories/${id}`).then((r) => r.data),

  create: (payload: CreateRepositoryPayload) =>
    apiClient.post<Repository>("/repositories", payload).then((r) => r.data),

  listBranches: (id: number) =>
    apiClient.get<Branch[]>(`/repositories/${id}/branches`).then((r) => r.data),

  createBranch: (id: number, payload: CreateBranchPayload) =>
    apiClient.post<Branch>(`/repositories/${id}/branches`, payload).then((r) => r.data),

  toggleStar: (id: number) =>
    apiClient.post<{ starred: boolean }>(`/repositories/${id}/star`).then((r) => r.data),

  getStarStatus: (id: number) =>
    apiClient.get<{ starred: boolean }>(`/repositories/${id}/star`).then((r) => r.data),

  listFiles: (id: number, branch = "main", path?: string) =>
    apiClient
      .get<FileTreeEntry[]>(`/repositories/${id}/files`, {
        params: { branch, ...(path ? { path } : {}) },
      })
      .then((r) => r.data),

  getFile: (id: number, branch: string, path: string) =>
    apiClient
      .get<FileContent>(`/repositories/${id}/files/content`, { params: { branch, path } })
      .then((r) => r.data),

  upsertFile: (id: number, payload: UpsertFilePayload) =>
    apiClient.put<FileContent>(`/repositories/${id}/files`, payload).then((r) => r.data),

  deleteFile: (id: number, branch: string, path: string) =>
    apiClient.delete(`/repositories/${id}/files`, { params: { branch, path } }),

  listCollaborators: (id: number) =>
    apiClient.get<CollaboratorEntry[]>(`/repositories/${id}/collaborators`).then((r) => r.data),

  addCollaborator: (id: number, username: string, role: string) =>
    apiClient.post(`/repositories/${id}/collaborators`, { username, role }),
};
