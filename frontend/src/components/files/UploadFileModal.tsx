import { useRef, useState, type ChangeEvent, type FormEvent } from "react";
import { repositoryApi } from "@/api/repositories";

interface Props {
  repositoryId: number;
  branch: string;
  currentPath: string;
  onClose: () => void;
  onSuccess: () => void;
}

export function UploadFileModal({ repositoryId, branch, currentPath, onClose, onSuccess }: Props) {
  const [tab, setTab] = useState<"upload" | "edit">("upload");
  const [filePath, setFilePath] = useState(currentPath || "");
  const [content, setContent] = useState("");
  const [commitMessage, setCommitMessage] = useState("");
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  async function handleFileSelect(e: ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0];
    if (!file) return;
    const text = await file.text();
    setContent(text);
    if (!filePath) setFilePath(currentPath ? `${currentPath}/${file.name}` : file.name);
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!filePath.trim() || !commitMessage.trim()) {
      setError("File path and commit message are required.");
      return;
    }
    setError(null);
    setUploading(true);
    try {
      await repositoryApi.upsertFile(repositoryId, {
        path: filePath.trim(),
        content,
        commitMessage: commitMessage.trim(),
        branch,
      });
      onSuccess();
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || "Failed to save file.");
    } finally {
      setUploading(false);
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 px-4">
      <div className="w-full max-w-2xl rounded-lg bg-white shadow-xl">
        <div className="flex items-center justify-between border-b border-gray-200 px-6 py-4">
          <h2 className="text-base font-semibold text-gray-900">Upload / Edit file on <code className="text-indigo-600">{branch}</code></h2>
          <button onClick={onClose} className="text-gray-400 hover:text-gray-600 text-xl leading-none">×</button>
        </div>

        {/* Tab switcher */}
        <div className="flex gap-4 border-b border-gray-200 px-6 pt-3 text-sm">
          <button
            onClick={() => setTab("upload")}
            className={`border-b-2 pb-2 ${tab === "upload" ? "border-indigo-600 font-medium text-indigo-700" : "border-transparent text-gray-500"}`}
          >
            Upload file
          </button>
          <button
            onClick={() => setTab("edit")}
            className={`border-b-2 pb-2 ${tab === "edit" ? "border-indigo-600 font-medium text-indigo-700" : "border-transparent text-gray-500"}`}
          >
            Create / Edit manually
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4 px-6 py-5">
          {tab === "upload" && (
            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Choose file</label>
              <input
                ref={fileInputRef}
                type="file"
                onChange={handleFileSelect}
                className="w-full text-sm text-gray-600 file:mr-3 file:rounded file:border-0 file:bg-indigo-50 file:px-3 file:py-1.5 file:text-sm file:font-medium file:text-indigo-700 hover:file:bg-indigo-100"
              />
            </div>
          )}

          <div>
            <label className="mb-1 block text-sm font-medium text-gray-700">File path</label>
            <input
              value={filePath}
              onChange={(e) => setFilePath(e.target.value)}
              placeholder="e.g. src/main/App.java"
              className="w-full rounded border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              required
            />
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium text-gray-700">Content</label>
            <textarea
              value={content}
              onChange={(e) => setContent(e.target.value)}
              rows={tab === "edit" ? 12 : 6}
              placeholder="File content…"
              className="w-full rounded border border-gray-300 px-3 py-2 font-mono text-xs focus:border-indigo-500 focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium text-gray-700">Commit message</label>
            <input
              value={commitMessage}
              onChange={(e) => setCommitMessage(e.target.value)}
              placeholder="Add initial file"
              className="w-full rounded border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              required
            />
          </div>

          {error && <p className="text-sm text-red-600">{error}</p>}

          <div className="flex justify-end gap-2 pt-1">
            <button type="button" onClick={onClose} className="rounded border border-gray-300 px-4 py-2 text-sm text-gray-700 hover:bg-gray-50">
              Cancel
            </button>
            <button
              type="submit"
              disabled={uploading}
              className="rounded bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {uploading ? "Saving…" : "Commit file"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
