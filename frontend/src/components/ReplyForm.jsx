import { useState } from "react";
import { replyToReview } from "../services/reviewApi";
import { errorMessage } from "../utils/errors";

const MAX_REPLY_LENGTH = 1000;

export default function ReplyForm({ review, onSaved, onCancel }) {
  const [text, setText] = useState(review.ownerReply?.text ?? "");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const editing = Boolean(review.ownerReply);

  async function handleSubmit(event) {
    event.preventDefault();
    const trimmedText = text.trim();
    if (!trimmedText) {
      setError("Reply text is required.");
      return;
    }

    setError("");
    setBusy(true);
    try {
      await replyToReview(review.id, { text: trimmedText });
      onSaved();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className="form reply-form" onSubmit={handleSubmit}>
      <label htmlFor={`reply-${review.id}`}>{editing ? "Edit your reply" : "Your reply"}</label>
      {error && <p className="message message-error" role="alert">{error}</p>}
      <textarea
        id={`reply-${review.id}`}
        rows={3}
        maxLength={MAX_REPLY_LENGTH}
        value={text}
        onChange={(event) => {
          setText(event.target.value);
          setError("");
        }}
        required
      />
      <small className="muted">{text.length} / {MAX_REPLY_LENGTH}</small>
      <div className="form-actions">
        <button className="button" type="submit" disabled={busy || !text.trim()}>
          {busy ? "Saving..." : editing ? "Save reply" : "Post reply"}
        </button>
        <button className="button button-secondary" type="button" onClick={onCancel} disabled={busy}>
          Cancel
        </button>
      </div>
    </form>
  );
}
