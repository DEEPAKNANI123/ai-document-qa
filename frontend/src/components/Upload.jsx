import { api } from "../api";
import { useState } from "react";

export default function Upload({ setDocId }) {
  const [file, setFile] = useState(null);
  const [type, setType] = useState("pdf");

  const upload = async () => {
    const formData = new FormData();
    formData.append("file", file);

    const endpoint =
      type === "pdf"
        ? "/upload-pdf"
        : type === "audio"
        ? "/upload-audio"
        : "/upload-video";

    const res = await api.post(endpoint, formData);
    setDocId(res.data.id);
    alert("Uploaded successfully");
  };

  return (
    <div>
      <h3>Upload File</h3>
      <select onChange={e => setType(e.target.value)}>
        <option value="pdf">PDF</option>
        <option value="audio">Audio</option>
        <option value="video">Video</option>
      </select>
      <input type="file" onChange={e => setFile(e.target.files[0])} />
      <button onClick={upload}>Upload</button>
    </div>
  );
}
