import { Navigate, Route, Routes } from "react-router-dom";
import { Navbar } from "@/components/layout/Navbar";
import { RequireAuth } from "@/components/layout/RequireAuth";
import { LoginPage } from "@/pages/LoginPage";
import { RegisterPage } from "@/pages/RegisterPage";
import { RepositoryListPage } from "@/pages/RepositoryListPage";
import { NewRepositoryPage } from "@/pages/NewRepositoryPage";
import { RepositoryDetailPage } from "@/pages/RepositoryDetailPage";
import { FileBrowserPage } from "@/pages/FileBrowserPage";
import { NewPullRequestPage } from "@/pages/NewPullRequestPage";
import { PullRequestDetailPage } from "@/pages/PullRequestDetailPage";

export default function App() {
  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        <Route element={<RequireAuth />}>
          <Route path="/" element={<RepositoryListPage />} />
          <Route path="/repositories/new" element={<NewRepositoryPage />} />
          <Route path="/repositories/:repositoryId" element={<RepositoryDetailPage />} />
          <Route path="/repositories/:repositoryId/files" element={<FileBrowserPage />} />
          <Route path="/repositories/:repositoryId/pulls/new" element={<NewPullRequestPage />} />
          <Route path="/repositories/:repositoryId/pulls/:number" element={<PullRequestDetailPage />} />
          {/* legacy redirect: /repositories/:id/pulls → detail page */}
          <Route path="/repositories/:repositoryId/pulls" element={<RepositoryDetailPage />} />
        </Route>

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </div>
  );
}
