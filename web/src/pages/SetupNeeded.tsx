export function SetupNeeded() {
  return (
    <main className="center-screen">
      <div className="card narrow">
        <h1 className="h2">Firebase isn't connected yet</h1>
        <p>
          This build has no Firebase web config. Copy <code>web/.env.example</code> to <code>web/.env.local</code>,
          fill in the values from the Firebase console for the <strong>old-bones</strong> project, and rebuild.
        </p>
      </div>
    </main>
  );
}
