import { useEffect, useState, useCallback } from "react";
import { Link, useParams, useSearchParams } from "react-router-dom";
import { repositoryApi } from "@/api/repositories";
import { useAuth } from "@/hooks/useAuth";
import type { Branch, FileContent, FileTreeEntry, Repository } from "@/types";
import { UploadFileModal } from "@/components/files/UploadFileModal";
import { CreateBranchModal } from "@/components/files/CreateBranchModal";

function formatBytes(b: number) {
  if (b < 1024) return `${b} B`;
  if (b < 1024 * 1024) return `${(b / 1024).toFixed(1)} KB`;
  return `${(b / (1024 * 1024)).toFixed(1)} MB`;
}

function timeAgo(iso: string) {
  const diff = Date.now() - new Date(iso).getTime();
  const mins = Math.floor(diff / 60000);
  if (mins < 1) return "just now";
  if (mins < 60) return `${mins}m ago`;
  const hrs = Math.floor(mins / 60);
  if (hrs < 24) return `${hrs}h ago`;
  const days = Math.floor(hrs / 24);
  return `${days}d ago`;
}

export function FileBrowserPage() {
  const { repositoryId } = useParams<{ repositoryId: string }>();
  const [searchParams, setSearchParams] = useSearchParams();
  const { isAuthenticated } = useAuth();

  const id = Number(repositoryId);
  const branch = searchParams.get("branch") || "main";
  const dirPath = searchParams.get("path") || "";

  const [repo, setRepo] = useState<Repository | null>(null);
  const [branches, setBranches] = useState<Branch[]>([]);
  const [entries, setEntries] = useState<FileTreeEntry[]>([]);
  const [selectedFile, setSelectedFile] = useState<FileContent | null>(null);
  const [loading, setLoading] = useState(true);
  const [starred, setStarred] = useState(false);
  const [showUpload, setShowUpload] = useState(false);
  const [showNewBranch, setShowNewBranch] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setSelectedFile(null);
    try {
      const [repoData, branchList, tree] = await Promise.all([
        repositoryApi.getById(id),
        repositoryApi.listBranches(id),
        repositoryApi.listFiles(id, branch, dirPath || undefined),
      ]);
      setRepo(repoData);
      setBranches(branchList);
      setEntries(tree);
      if (isAuthenticated) {
        const s = await repositoryApi.getStarStatus(id);
        setStarred(s.starred);
      }
    } finally {
      setLoading(false);
    }
  }, [id, branch, dirPath, isAuthenticated]);

  useEffect(() => { load(); }, [load]);

  async function openFile(path: string) {
    const file = await repositoryApi.getFile(id, branch, path);
    setSelectedFile(file);
  }

  function navigate_dir(path: string) {
    setSearchParams({ branch, path });
  }

  function goUp() {
    const parts = dirPath.split("/").filter(Boolean);
    parts.pop();
    setSearchParams({ branch, ...(parts.length ? { path: parts.join("/") } : {}) });
  }

  async function handleStar() {
    const res = await repositoryApi.toggleStar(id);
    setStarred(res.starred);
    setRepo((r) => r ? { ...r, starCount: r.starCount + (res.starred ? 1 : -1) } : r);
  }

  if (loading) return <p className="mx-auto max-w-5xl px-4 py-8 text-sm text-gray-500">Loading…</p>;
  if (!repo) return <p className="mx-auto max-w-5xl px-4 py-8 text-sm text-red-600">Repository not found.</p>;

  const breadcrumbs = dirPath ? dirPath.split("/").filter(Boolean) : [];

  return (
    <div className="mx-auto max-w-5xl px-4 py-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-semibold text-gray-900">
            <Link to="/" className="text-indigo-600 hover:underline">{repo.owner.username}</Link>
            {" / "}
            <span>{repo.name}</span>
          </h1>
          {repo.description && <p className="mt-1 text-sm text-gray-500">{repo.description}</p>}
        </div>
        <div className="flex items-center gap-2">
          {isAuthenticated && (
            <button
              onClick={handleStar}
              className={`flex items-center gap-1 rounded border px-3 py-1.5 text-sm font-medium transition ${
                starred ? "border-yellow-400 bg-yellow-50 text-yellow-700" : "border-gray-300 bg-white text-gray-700 hover:bg-gray-50"
              }`}
            >
              {starred ? "★" : "☆"} {starred ? "Starred" : "Star"} · {repo.starCount}
            </button>
          )}
          <Link
            to={`/repositories/${id}/pulls`}
            className="rounded border border-gray-300 bg-white px-3 py-1.5 text-sm font-medium text-gray-700 hover:bg-gray-50"
          >
            Pull requests
          </Link>
        </div>
      </div>

      {/* Branch selector + actions */}
      <div className="mt-4 flex flex-wrap items-center gap-2">
        <select
          value={branch}
          onChange={(e) => setSearchParams({ branch: e.target.value })}
          className="rounded border border-gray-300 bg-white px-3 py-1.5 text-sm text-gray-700 focus:border-indigo-500 focus:outline-none"
        >
          {branches.map((b) => (
            <option key={b.id} value={b.name}>{b.name}</option>
          ))}
        </select>

        {isAuthenticated && (
          <>
            <button
              onClick={() => setShowNewBranch(true)}
              className="rounded border border-gray-300 bg-white px-3 py-1.5 text-sm text-gray-700 hover:bg-gray-50"
            >
              + New branch
            </button>
            <button
              onClick={() => setShowUpload(true)}
              className="rounded bg-indigo-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-indigo-700"
            >
              Upload / Edit file
            </button>
          </>
        )}
      </div>

      {/* Breadcrumb */}
      {(breadcrumbs.length > 0 || selectedFile) && (
        <div className="mt-3 flex items-center gap-1 text-sm text-gray-600">
          <button onClick={() => { setSelectedFile(null); setSearchParams({ branch }); }} className="text-indigo-600 hover:underline">
            {repo.name}
          </button>
          {breadcrumbs.map((part, i) => (
            <span key={i} className="flex items-center gap-1">
              <span>/</span>
              <button
                onClick={() => {
                  setSelectedFile(null);
                  navigate_dir(breadcrumbs.slice(0, i + 1).join("/"));
                }}
                className="text-indigo-600 hover:underline"
              >
                {part}
              </button>
            </span>
          ))}
          {selectedFile && (
            <span className="flex items-center gap-1">
              <span>/</span>
              <span className="font-medium text-gray-900">{selectedFile.name}</span>
            </span>
          )}
        </div>
      )}

      {/* File viewer */}
      {selectedFile ? (
        <div className="mt-4 rounded-md border border-gray-200 bg-white">
          <div className="flex items-center justify-between border-b border-gray-200 px-4 py-2">
            <span className="text-sm font-medium text-gray-700">{selectedFile.name}</span>
            <div className="flex items-center gap-3 text-xs text-gray-500">
              <span>{formatBytes(selectedFile.size)}</span>
              {selectedFile.committedBy && <span>Last edit by <strong>{selectedFile.committedBy}</strong></span>}
              {selectedFile.commitMessage && <span className="italic">"{selectedFile.commitMessage}"</span>}
            </div>
          </div>
          <pre className="overflow-auto p-4 text-xs leading-relaxed text-gray-800 font-mono max-h-[600px]">
            {selectedFile.content}
          </pre>
        </div>
      ) : (
        /* File tree */
        <div className="mt-4 overflow-hidden rounded-md border border-gray-200 bg-white">
          {dirPath && (
            <button
              onClick={goUp}
              className="flex w-full items-center gap-2 border-b border-gray-100 px-4 py-2.5 text-sm text-indigo-600 hover:bg-gray-50"
            >
              📁 ..
            </button>
          )}
          {entries.length === 0 && (
            <p className="px-4 py-8 text-center text-sm text-gray-400">
              No files yet.{isAuthenticated ? " Upload one to get started." : ""}
            </p>
          )}
          {entries.map((entry) => (
            <div
              key={entry.path}
              className="flex items-center justify-between border-b border-gray-100 px-4 py-2.5 last:border-0 hover:bg-gray-50 cursor-pointer"
              onClick={() =>
                entry.type === "dir"
                  ? navigate_dir(entry.path)
                  : openFile(entry.path)
              }
            >
              <div className="flex items-center gap-2 text-sm min-w-0">
                <span>{entry.type === "dir" ? "📁" : "📄"}</span>
                <span className={`truncate font-medium ${entry.type === "dir" ? "text-indigo-700" : "text-gray-800"}`}>
                  {entry.name}
                </span>
              </div>
              <div className="flex items-center gap-6 text-xs text-gray-400 shrink-0 ml-4">
                {entry.commitMessage && <span className="max-w-xs truncate italic hidden sm:block">{entry.commitMessage}</span>}
                {entry.committedAt && <span className="whitespace-nowrap">{timeAgo(entry.committedAt)}</span>}
                {entry.type === "file" && entry.size > 0 && <span>{formatBytes(entry.size)}</span>}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Modals */}
      {showUpload && (
        <UploadFileModal
          repositoryId={id}
          branch={branch}
          currentPath={selectedFile?.path || dirPath || ""}
          onClose={() => setShowUpload(false)}
          onSuccess={() => { setShowUpload(false); load(); }}
        />
      )}
      {showNewBranch && (
        <CreateBranchModal
          repositoryId={id}
          currentBranch={branch}
          onClose={() => setShowNewBranch(false)}
          onSuccess={(newBranch) => {
            setShowNewBranch(false);
            setBranches((prev) => [...prev, { id: Date.now(), name: newBranch, headCommitSha: null }]);
            setSearchParams({ branch: newBranch });
          }}
        />
      )}
    </div>
  );
}
