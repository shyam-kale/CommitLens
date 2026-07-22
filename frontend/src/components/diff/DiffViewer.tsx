import { Fragment, useState } from "react";
import type { DiffLine, FileDiff } from "@/types";
import { InlineCommentForm } from "@/components/diff/InlineCommentForm";

interface DiffViewerProps {
  fileDiff: FileDiff;
  onAddComment: (filePath: string, lineNumber: number, body: string) => Promise<void>;
}

function lineRowClasses(type: DiffLine["type"]): string {
  switch (type) {
    case "ADDED":
      return "bg-diffadd";
    case "REMOVED":
      return "bg-diffdel";
    default:
      return "bg-white";
  }
}

function lineMarker(type: DiffLine["type"]): string {
  if (type === "ADDED") return "+";
  if (type === "REMOVED") return "-";
  return " ";
}

export function DiffViewer({ fileDiff, onAddComment }: DiffViewerProps) {
  const [activeCommentLine, setActiveCommentLine] = useState<number | null>(null);

  const commentableLineKey = (line: DiffLine) => line.newLineNo ?? line.oldLineNo ?? -1;

  async function handleSubmit(lineNumber: number, body: string) {
    await onAddComment(fileDiff.filePath, lineNumber, body);
    setActiveCommentLine(null);
  }

  return (
    <div className="mb-6 overflow-hidden rounded-md border border-gray-200">
      <div className="flex items-center justify-between border-b border-gray-200 bg-gray-50 px-4 py-2 text-sm font-mono text-gray-800">
        <span>{fileDiff.filePath}</span>
        <span className="text-xs">
          <span className="text-green-700">+{fileDiff.additions}</span>{" "}
          <span className="text-red-700">-{fileDiff.deletions}</span>
        </span>
      </div>

      <table className="w-full border-collapse font-mono text-xs">
        <tbody>
          {fileDiff.lines.map((line, idx) => {
            const key = commentableLineKey(line);
            const isCommentable = line.type !== "REMOVED" && key > 0;

            return (
              <Fragment key={idx}>
                <tr className={`${lineRowClasses(line.type)} group`}>
                  <td className="w-10 select-none border-r border-gray-100 px-2 text-right text-gray-400">
                    {line.oldLineNo ?? ""}
                  </td>
                  <td className="w-10 select-none border-r border-gray-100 px-2 text-right text-gray-400">
                    {line.newLineNo ?? ""}
                  </td>
                  <td className="w-4 select-none text-center text-gray-400">
                    {lineMarker(line.type)}
                  </td>
                  <td className="px-2 py-0.5 whitespace-pre">
                    <span dangerouslySetInnerHTML={{ __html: line.highlightedHtml || line.content }} />
                  </td>
                  <td className="w-8 text-center">
                    {isCommentable && (
                      <button
                        onClick={() => setActiveCommentLine(activeCommentLine === key ? null : key)}
                        className="invisible rounded bg-indigo-100 px-1 text-indigo-700 group-hover:visible"
                        title="Add a comment on this line"
                      >
                        +
                      </button>
                    )}
                  </td>
                </tr>
                {activeCommentLine === key && (
                  <tr>
                    <td colSpan={5} className="border-t border-gray-200 bg-gray-50 p-3">
                      <InlineCommentForm
                        onCancel={() => setActiveCommentLine(null)}
                        onSubmit={(body) => handleSubmit(key, body)}
                      />
                    </td>
                  </tr>
                )}
              </Fragment>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
