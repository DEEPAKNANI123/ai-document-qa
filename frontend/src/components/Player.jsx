export default function Player({ src, type }) {
  const playFrom = (seconds) => {
    const el = document.getElementById("media");
    el.currentTime = seconds;
    el.play();
  };

  return (
    <div>
      <h3>Player</h3>
      {type === "audio" ? (
        <audio id="media" controls src={src} />
      ) : (
        <video id="media" width="400" controls src={src} />
      )}
      <br />
      <button onClick={() => playFrom(30)}>▶ Play from 00:30</button>
    </div>
  );
}
