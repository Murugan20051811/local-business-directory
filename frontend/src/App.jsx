import { Route, Routes } from "react-router-dom";
import Layout from "./components/Layout";
import HomePage from "./pages/HomePage";
import MapPage from "./pages/MapPage";
import NotFoundPage from "./pages/NotFoundPage";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import BusinessPage from "./pages/BusinessPage";
import ProfilePage from "./pages/ProfilePage";
import OwnerLayout from "./components/OwnerLayout";
import OwnerDashboardPage from "./pages/OwnerDashboardPage";
import OwnerListingsPage from "./pages/OwnerListingsPage";
import OwnerBusinessFormPage from "./pages/OwnerBusinessFormPage";
import OwnerOffersPage from "./pages/OwnerOffersPage";
import OwnerReviewsPage from "./pages/OwnerReviewsPage";
import AdminLayout from "./components/AdminLayout";
import AdminBusinessesPage from "./pages/AdminBusinessesPage";
import AdminDashboardPage from "./pages/AdminDashboardPage";
import AdminUsersPage from "./pages/AdminUsersPage";
import AdminCategoriesPage from "./pages/AdminCategoriesPage";
import AdminReviewsPage from "./pages/AdminReviewsPage";
import AdminReportsPage from "./pages/AdminReportsPage";

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/map" element={<MapPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/businesses/:id" element={<BusinessPage />} />
        <Route path="/profile" element={<ProfilePage />} />
        <Route path="/owner" element={<OwnerLayout />}>
          <Route index element={<OwnerDashboardPage />} />
          <Route path="listings" element={<OwnerListingsPage />} />
          <Route path="listings/new" element={<OwnerBusinessFormPage />} />
          <Route path="listings/:id/edit" element={<OwnerBusinessFormPage />} />
          <Route path="listings/:id/offers" element={<OwnerOffersPage />} />
          <Route path="listings/:id/reviews" element={<OwnerReviewsPage />} />
        </Route>
        <Route path="/admin" element={<AdminLayout />}>
          <Route index element={<AdminDashboardPage />} />
          <Route path="businesses" element={<AdminBusinessesPage />} />
          <Route path="users" element={<AdminUsersPage />} />
          <Route path="categories" element={<AdminCategoriesPage />} />
          <Route path="reviews" element={<AdminReviewsPage />} />
          <Route path="reports" element={<AdminReportsPage />} />
        </Route>
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
}