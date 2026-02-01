import { api } from "../api";
import { useState } from "react";

export default function Summary({ docId }) {
  const [summary, setSummary] = useState("");

  const summarize = async () => {
    const res = await api.post("/summary", {
      documentId: docId
    });
    setSummary(res.data);
  };

  return (
    <div>
      <h3>Summary</h3>
      <button onClick={summarize}>Generate Summary</button>
      <p>{summary}</p>
    </div>
  );
}
