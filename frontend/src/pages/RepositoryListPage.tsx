import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { repositoryApi } from "@/api/repositories";
import type { Repository } from "@/types";

export function RepositoryListPage() {
  const [repositories, setRepositories] = useState<Repository[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    repositoryApi
      .list()
      .then(setRepositories)
      .catch(() => setError("Could not load repositories."))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      <div className="mb-6 flex items-center justify-between">
        <h1 className="text-xl font-semibold">Repositories</h1>
        <Link
          to="/repositories/new"
          className="rounded bg-indigo-600 px-4 py-2 text-sm text-white hover:bg-indigo-700"
        >
          New repository
        </Link>
      </div>

      {loading && <p className="text-sm text-gray-500">Loading...</p>}
      {error && <p className="text-sm text-red-600">{error}</p>}

      <ul className="divide-y divide-gray-200 rounded-md border border-gray-200 bg-white">
        {repositories.map((repo) => (
          <li key={repo.id} className="px-4 py-3 hover:bg-gray-50">
            <Link to={`/repositories/${repo.id}`} className="block">
              <div className="flex items-center gap-2">
                <span className="font-medium text-indigo-700">
                  {repo.owner.username}/{repo.name}
                </span>
                <span className="rounded border border-gray-300 px-1.5 py-0.5 text-xs text-gray-500">
                  {repo.visibility.toLowerCase()}
                </span>
              </div>
              {repo.description && (
                <p className="mt-1 text-sm text-gray-600">{repo.description}</p>
              )}
            </Link>
          </li>
        ))}
        {!loading && repositories.length === 0 && (
          <li className="px-4 py-6 text-center text-sm text-gray-500">
            No repositories yet. Create your first one.
          </li>
        )}
      </ul>
    </div>
  );
}
