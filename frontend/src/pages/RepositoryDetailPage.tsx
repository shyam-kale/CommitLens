import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { repositoryApi } from "@/api/repositories";
import { pullRequestApi } from "@/api/pullRequests";
import { useAuth } from "@/hooks/useAuth";
import type { CollaboratorEntry, PullRequest, PullRequestStatus, Repository } from "@/types";

const STATUS_STYLES: Record<PullRequestStatus, string> = {
  OPEN: "bg-green-100 text-green-800",
  MERGED: "bg-purple-100 text-purple-800",
  CLOSED: "bg-gray-200 text-gray-700",
};

export function RepositoryDetailPage() {
  const { repositoryId } = useParams<{ repositoryId: string }>();
  const { user, isAuthenticated } = useAuth();
  const id = Number(repositoryId);

  const [repository, setRepository] = useState<Repository | null>(null);
  const [pullRequests, setPullRequests] = useState<PullRequest[]>([]);
  const [collaborators, setCollaborators] = useState<CollaboratorEntry[]>([]);
  const [loading, setLoading] = useState(true);
  const [starred, setStarred] = useState(false);
  const [activeTab, setActiveTab] = useState<"pulls" | "settings">("pulls");
  const [newCollabUsername, setNewCollabUsername] = useState("");
  const [collabError, setCollabError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    Promise.all([
      repositoryApi.getById(id),
      pullRequestApi.list(id),
      repositoryApi.listCollaborators(id),
    ]).then(([repo, prs, collabs]) => {
      setRepository(repo);
      setPullRequests(prs);
      setCollaborators(collabs);
    }).finally(() => setLoading(false));

    if (isAuthenticated) {
      repositoryApi.getStarStatus(id).then((s) => setStarred(s.starred));
    }
  }, [id, isAuthenticated]);

  async function handleStar() {
    const res = await repositoryApi.toggleStar(id);
    setStarred(res.starred);
    setRepository((r) => r ? { ...r, starCount: r.starCount + (res.starred ? 1 : -1) } : r);
  }

  async function handleAddCollaborator() {
    setCollabError(null);
    try {
      await repositoryApi.addCollaborator(id, newCollabUsername, "CONTRIBUTOR");
      const updated = await repositoryApi.listCollaborators(id);
      setCollaborators(updated);
      setNewCollabUsername("");
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setCollabError(msg || "Failed to add collaborator.");
    }
  }

  if (loading) return <p className="mx-auto max-w-4xl px-4 py-8 text-sm text-gray-500">Loading...</p>;
  if (!repository) return <p className="mx-auto max-w-4xl px-4 py-8 text-sm text-red-600">Repository not found.</p>;

  const isOwner = user && collaborators.some((c) => c.user.id === user.id && c.role === "OWNER");

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      {/* Header */}
      <div className="flex items-start justify-between">
        <div>
          <h1 className="text-xl font-semibold text-gray-900">
            {repository.owner.username}/{repository.name}
          </h1>
          {repository.description && <p className="mt-1 text-sm text-gray-500">{repository.description}</p>}
          <div className="mt-2 flex items-center gap-3 text-sm text-gray-500">
            <span className="rounded-full border border-gray-300 px-2 py-0.5 text-xs">{repository.visibility}</span>
            <span>⭐ {repository.starCount} stars</span>
          </div>
        </div>
        <div className="flex items-center gap-2">
          {isAuthenticated && (
            <button
              onClick={handleStar}
              className={`flex items-center gap-1 rounded border px-3 py-1.5 text-sm font-medium transition ${
                starred ? "border-yellow-400 bg-yellow-50 text-yellow-700" : "border-gray-300 bg-white text-gray-700 hover:bg-gray-50"
              }`}
            >
              {starred ? "★ Starred" : "☆ Star"} · {repository.starCount}
            </button>
          )}
          <Link
            to={`/repositories/${id}/files`}
            className="rounded border border-gray-300 bg-white px-3 py-1.5 text-sm font-medium text-gray-700 hover:bg-gray-50"
          >
            📁 Files
          </Link>
        </div>
      </div>

      {/* Tabs */}
      <div className="mt-6 flex gap-4 border-b border-gray-200 text-sm">
        <button
          onClick={() => setActiveTab("pulls")}
          className={`border-b-2 px-1 py-2 ${activeTab === "pulls" ? "border-indigo-600 font-medium text-indigo-700" : "border-transparent text-gray-500"}`}
        >
          Pull requests ({pullRequests.filter((p) => p.status === "OPEN").length} open)
        </button>
        {isOwner && (
          <button
            onClick={() => setActiveTab("settings")}
            className={`border-b-2 px-1 py-2 ${activeTab === "settings" ? "border-indigo-600 font-medium text-indigo-700" : "border-transparent text-gray-500"}`}
          >
            Collaborators
          </button>
        )}
      </div>

      {/* Pull requests tab */}
      {activeTab === "pulls" && (
        <div className="mt-4">
          <div className="flex items-center justify-between mb-3">
            <span className="text-sm text-gray-600">{pullRequests.length} pull request(s)</span>
            {isAuthenticated && (
              <Link
                to={`/repositories/${id}/pulls/new`}
                className="rounded bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
              >
                New pull request
              </Link>
            )}
          </div>
          <ul className="divide-y divide-gray-200 rounded-md border border-gray-200 bg-white">
            {pullRequests.map((pr) => (
              <li key={pr.id} className="px-4 py-3 hover:bg-gray-50">
                <Link to={`/repositories/${id}/pulls/${pr.number}`} className="flex items-center gap-3">
                  <span className={`rounded px-2 py-0.5 text-xs font-medium ${STATUS_STYLES[pr.status]}`}>
                    {pr.status}
                  </span>
                  <span className="font-medium text-gray-900">{pr.title}</span>
                  <span className="text-sm text-gray-500">
                    #{pr.number} by {pr.author.username}
                  </span>
                </Link>
              </li>
            ))}
            {pullRequests.length === 0 && (
              <li className="px-4 py-6 text-center text-sm text-gray-500">No pull requests yet.</li>
            )}
          </ul>
        </div>
      )}

      {/* Collaborators tab */}
      {activeTab === "settings" && isOwner && (
        <div className="mt-4 space-y-5">
          <div>
            <h3 className="mb-3 text-sm font-semibold text-gray-700">Collaborators</h3>
            <ul className="divide-y divide-gray-200 rounded-md border border-gray-200 bg-white">
              {collaborators.map((c) => (
                <li key={c.id} className="flex items-center justify-between px-4 py-3">
                  <span className="text-sm font-medium text-gray-800">{c.user.username}</span>
                  <span className="rounded bg-gray-100 px-2 py-0.5 text-xs text-gray-600">{c.role}</span>
                </li>
              ))}
            </ul>
          </div>
          <div className="rounded-md border border-gray-200 bg-white p-4">
            <h4 className="mb-3 text-sm font-medium text-gray-700">Add collaborator</h4>
            <div className="flex gap-2">
              <input
                value={newCollabUsername}
                onChange={(e) => setNewCollabUsername(e.target.value)}
                placeholder="Username"
                className="flex-1 rounded border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
              <button
                onClick={handleAddCollaborator}
                className="rounded bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700"
              >
                Add
              </button>
            </div>
            {collabError && <p className="mt-2 text-xs text-red-600">{collabError}</p>}
          </div>
        </div>
      )}
    </div>
  );
}
