import { useState } from "react";
import Upload from "./components/Upload";
import Chat from "./components/Chat";
import Summary from "./components/Summary";

function App() {
  const [docId, setDocId] = useState(null);

  return (
    <div>
      <h2>AI Document Q&A</h2>
      <Upload setDocId={setDocId} />
      {docId && (
        <>
          <Chat docId={docId} />
          <Summary docId={docId} />
        </>
      )}
    </div>
  );
}

export default App;
