import { useEffect, useState, useCallback } from "react";
import { useParams } from "react-router-dom";
import { pullRequestApi, reviewApi, commentApi, checkApi } from "@/api/pullRequests";
import type { Check, Comment, FileDiff, PullRequest, Review } from "@/types";
import { DiffViewer } from "@/components/diff/DiffViewer";
import { CommentThread } from "@/components/pr/CommentThread";

type Tab = "conversation" | "files";

const CHECK_ICON: Record<Check["status"], string> = {
  SUCCESS: "\u2705",
  FAILURE: "\u274c",
  PENDING: "\u23f3",
};

export function PullRequestDetailPage() {
  const { repositoryId, number } = useParams<{ repositoryId: string; number: string }>();
  const repoId = Number(repositoryId);
  const prNumber = Number(number);

  const [pullRequest, setPullRequest] = useState<PullRequest | null>(null);
  const [diffs, setDiffs] = useState<FileDiff[]>([]);
  const [comments, setComments] = useState<Comment[]>([]);
  const [reviews, setReviews] = useState<Review[]>([]);
  const [checks, setChecks] = useState<Check[]>([]);
  const [tab, setTab] = useState<Tab>("conversation");
  const [mergeError, setMergeError] = useState<string | null>(null);
  const [merging, setMerging] = useState(false);

  const loadAll = useCallback(async () => {
    const pr = await pullRequestApi.getByNumber(repoId, prNumber);
    setPullRequest(pr);

    const [diffData, commentData, reviewData, checkData] = await Promise.all([
      pullRequestApi.getDiff(repoId, prNumber),
      commentApi.list(pr.id),
      reviewApi.list(pr.id),
      checkApi.list(pr.id),
    ]);

    setDiffs(diffData);
    setComments(commentData);
    setReviews(reviewData);
    setChecks(checkData);
  }, [repoId, prNumber]);

  useEffect(() => {
    if (repoId && prNumber) {
      loadAll();
    }
  }, [repoId, prNumber, loadAll]);

  async function handleAddGeneralComment(body: string) {
    if (!pullRequest) return;
    await commentApi.create(pullRequest.id, body);
    const updated = await commentApi.list(pullRequest.id);
    setComments(updated);
  }

  async function handleAddInlineComment(filePath: string, lineNumber: number, body: string) {
    if (!pullRequest) return;
    await commentApi.create(pullRequest.id, body, filePath, lineNumber);
    const updated = await commentApi.list(pullRequest.id);
    setComments(updated);
  }

  async function handleReview(state: Review["state"]) {
    if (!pullRequest) return;
    await reviewApi.submit(pullRequest.id, state);
    const updated = await reviewApi.list(pullRequest.id);
    setReviews(updated);
  }

  async function handleMerge() {
    if (!pullRequest) return;
    setMergeError(null);
    setMerging(true);
    try {
      await pullRequestApi.merge(repoId, prNumber);
      await loadAll();
    } catch {
      setMergeError("This pull request cannot be merged yet. Check required approvals and status checks.");
    } finally {
      setMerging(false);
    }
  }

  if (!pullRequest) {
    return <p className="mx-auto max-w-5xl px-4 py-8 text-sm text-gray-500">Loading...</p>;
  }

  const approvals = reviews.filter((r) => r.state === "APPROVED").length;

  return (
    <div className="mx-auto max-w-5xl px-4 py-8">
      <h1 className="text-2xl font-semibold">
        {pullRequest.title} <span className="text-gray-400">#{pullRequest.number}</span>
      </h1>
      <p className="mt-1 text-sm text-gray-600">
        {pullRequest.author.username} wants to merge{" "}
        <code className="rounded bg-gray-100 px-1">{pullRequest.sourceBranch}</code> into{" "}
        <code className="rounded bg-gray-100 px-1">{pullRequest.targetBranch}</code>
      </p>

      <div className="mt-4 flex gap-4 border-b border-gray-200 text-sm">
        <button
          onClick={() => setTab("conversation")}
          className={`border-b-2 px-1 py-2 ${tab === "conversation" ? "border-indigo-600 font-medium text-indigo-700" : "border-transparent text-gray-500"}`}
        >
          Conversation
        </button>
        <button
          onClick={() => setTab("files")}
          className={`border-b-2 px-1 py-2 ${tab === "files" ? "border-indigo-600 font-medium text-indigo-700" : "border-transparent text-gray-500"}`}
        >
          Files changed ({diffs.length})
        </button>
      </div>

      <div className="mt-6 grid grid-cols-3 gap-6">
        <div className="col-span-2">
          {tab === "conversation" && (
            <CommentThread comments={comments} onAddComment={handleAddGeneralComment} />
          )}
          {tab === "files" &&
            diffs.map((fileDiff) => (
              <DiffViewer key={fileDiff.filePath} fileDiff={fileDiff} onAddComment={handleAddInlineComment} />
            ))}
        </div>

        <aside className="space-y-6">
          <div className="rounded-md border border-gray-200 bg-white p-4">
            <h3 className="mb-2 text-sm font-semibold text-gray-700">Reviewers</h3>
            <p className="mb-3 text-sm text-gray-600">
              {approvals} / {pullRequest.requiredApprovals} approval(s)
            </p>
            <div className="flex gap-2">
              <button
                onClick={() => handleReview("APPROVED")}
                className="rounded bg-green-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-green-700"
              >
                Approve
              </button>
              <button
                onClick={() => handleReview("CHANGES_REQUESTED")}
                className="rounded bg-red-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-red-700"
              >
                Request changes
              </button>
            </div>
          </div>

          <div className="rounded-md border border-gray-200 bg-white p-4">
            <h3 className="mb-2 text-sm font-semibold text-gray-700">Checks</h3>
            {checks.length === 0 && <p className="text-sm text-gray-500">No checks reported.</p>}
            <ul className="space-y-1 text-sm">
              {checks.map((check) => (
                <li key={check.id} className="flex items-center gap-2">
                  <span>{CHECK_ICON[check.status]}</span>
                  <span>{check.name}</span>
                </li>
              ))}
            </ul>
          </div>

          {pullRequest.status === "OPEN" && (
            <div className="rounded-md border border-gray-200 bg-white p-4">
              <button
                onClick={handleMerge}
                disabled={merging}
                className="w-full rounded bg-purple-600 px-4 py-2 text-sm font-medium text-white hover:bg-purple-700 disabled:opacity-50"
              >
                {merging ? "Merging..." : "Merge pull request"}
              </button>
              {mergeError && <p className="mt-2 text-xs text-red-600">{mergeError}</p>}
            </div>
          )}
        </aside>
      </div>
    </div>
  );
}
