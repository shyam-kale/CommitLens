import { useState } from "react";

interface InlineCommentFormProps {
  onSubmit: (body: string) => Promise<void>;
  onCancel: () => void;
}

export function InlineCommentForm({ onSubmit, onCancel }: InlineCommentFormProps) {
  const [body, setBody] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit() {
    if (!body.trim()) return;
    setSubmitting(true);
    try {
      await onSubmit(body.trim());
      setBody("");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="max-w-2xl">
      <textarea
        value={body}
        onChange={(e) => setBody(e.target.value)}
        placeholder="Leave a comment on this line..."
        rows={3}
        className="w-full rounded border border-gray-300 p-2 text-sm font-sans focus:border-indigo-500 focus:outline-none"
        autoFocus
      />
      <div className="mt-2 flex gap-2">
        <button
          onClick={handleSubmit}
          disabled={submitting || !body.trim()}
          className="rounded bg-indigo-600 px-3 py-1 text-sm font-sans text-white hover:bg-indigo-700 disabled:opacity-50"
        >
          {submitting ? "Commenting..." : "Comment"}
        </button>
        <button
          onClick={onCancel}
          className="rounded border border-gray-300 px-3 py-1 text-sm font-sans text-gray-700 hover:bg-gray-50"
        >
          Cancel
        </button>
      </div>
    </div>
  );
}
