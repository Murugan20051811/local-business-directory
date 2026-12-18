import { useState } from "react";
import { Link } from "react-router-dom";
import MyReview from "./MyReview";
import ReviewForm from "./ReviewForm";
import ReviewList from "./ReviewList";
import useApiData from "../hooks/useApiData";
import useAuth from "../hooks/useAuth";
import { fetchMyReview, fetchOwnedBusinessIds } from "../services/reviewApi";

export default function ReviewSection({ businessId, onChanged }) {
  const { user, isLoggedIn } = useAuth();
  const role = user?.role;
  const canWrite = isLoggedIn && (role === "USER" || role === "OWNER");
  const [version, setVersion] = useState(0);
  const [editing, setEditing] = useState(false);

  const owned = useApiData(fetchOwnedBusinessIds, [role ?? null, user?.id ?? null]);
  const mine = useApiData(
    fetchMyReview,
    [businessId, canWrite, user?.id ?? null],
    version
  );
  const ownsThisBusiness = role === "OWNER" && (owned.data?.includes(businessId) ?? false);

  function refresh() {
    setVersion((currentVersion) => currentVersion + 1);
    onChanged?.();
  }

  function handleSaved() {
    setEditing(false);
    refresh();
  }

  let writeArea;
  if (!isLoggedIn) {
    writeArea = <p><Link to="/login">Log in</Link> to write a review.</p>;
  } else if (role === "ADMIN") {
    writeArea = <p className="muted">Admins moderate reviews and do not write them.</p>;
  } else if (role !== "USER" && role !== "OWNER") {
    writeArea = <p className="muted">Your account cannot write reviews.</p>;
  } else if (role === "OWNER" && owned.loading) {
    writeArea = <p role="status">Loading your business listings...</p>;
  } else if (role === "OWNER" && owned.error) {
    writeArea = <p className="message message-error" role="alert">{owned.error}</p>;
  } else if (ownsThisBusiness) {
    writeArea = <p className="muted">You cannot review your own business.</p>;
  } else if (mine.loading) {
    writeArea = <p role="status">Loading your review...</p>;
  } else if (mine.error) {
    writeArea = <p className="message message-error" role="alert">{mine.error}</p>;
  } else if (mine.data && editing) {
    writeArea = (
      <ReviewForm
        businessId={businessId}
        review={mine.data}
        onSaved={handleSaved}
        onCancel={() => setEditing(false)}
      />
    );
  } else if (mine.data) {
    writeArea = <MyReview review={mine.data} onEdit={() => setEditing(true)} onDeleted={refresh} />;
  } else {
    writeArea = <ReviewForm businessId={businessId} onSaved={handleSaved} />;
  }

  return (
    <div>
      {writeArea}
      <ReviewList
        key={`${businessId}-${version}`}
        businessId={businessId}
        canReply={ownsThisBusiness}
        onReplied={refresh}
      />
    </div>
  );
}
