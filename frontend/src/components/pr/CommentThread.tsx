import { useState } from "react";
import type { Comment } from "@/types";

interface CommentThreadProps {
  comments: Comment[];
  onAddComment: (body: string) => Promise<void>;
}

function formatTimestamp(iso: string): string {
  return new Date(iso).toLocaleString(undefined, {
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

export function CommentThread({ comments, onAddComment }: CommentThreadProps) {
  const [draft, setDraft] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const generalComments = comments.filter((c) => !c.filePath);

  async function handleSubmit() {
    if (!draft.trim()) return;
    setSubmitting(true);
    try {
      await onAddComment(draft.trim());
      setDraft("");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="space-y-4">
      {generalComments.map((comment) => (
        <div key={comment.id} className="rounded-md border border-gray-200 bg-white p-4">
          <div className="mb-1 flex items-center gap-2 text-sm text-gray-500">
            <span className="font-semibold text-gray-900">{comment.author.username}</span>
            <span>commented on {formatTimestamp(comment.createdAt)}</span>
          </div>
          <p className="whitespace-pre-wrap text-sm text-gray-800">{comment.body}</p>
        </div>
      ))}

      <div className="rounded-md border border-gray-200 bg-white p-4">
        <textarea
          value={draft}
          onChange={(e) => setDraft(e.target.value)}
          placeholder="Leave a comment"
          rows={4}
          className="w-full rounded border border-gray-300 p-2 text-sm focus:border-indigo-500 focus:outline-none"
        />
        <div className="mt-2 flex justify-end">
          <button
            onClick={handleSubmit}
            disabled={submitting || !draft.trim()}
            className="rounded bg-indigo-600 px-4 py-1.5 text-sm text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            {submitting ? "Posting..." : "Comment"}
          </button>
        </div>
      </div>
    </div>
  );
}
