import { api } from "../api";
import { useState } from "react";

export default function Chat({ docId }) {
  const [question, setQuestion] = useState("");
  const [answer, setAnswer] = useState("");

  const ask = async () => {
    const res = await api.post("/chat", {
      documentId: docId,
      question
    });
    setAnswer(res.data);
  };

  return (
    <div>
      <h3>Ask AI</h3>
      <input
        placeholder="Ask something..."
        onChange={e => setQuestion(e.target.value)}
      />
      <button onClick={ask}>Ask</button>
      <p>{answer}</p>
    </div>
  );
}
