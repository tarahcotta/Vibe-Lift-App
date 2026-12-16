import { NavLink, Outlet } from "react-router-dom";

const links = [
  { to: "/", label: "Today", end: true },
  { to: "/plan", label: "Plan" },
  { to: "/progress", label: "Progress" },
  { to: "/history", label: "History" },
];

export function Layout() {
  return (
    <>
      <a className="skip-link" href="#main">Skip to content</a>
      <header className="topbar">
        <div className="topbar-inner">
          <NavLink to="/" className="brand" aria-label="Vital Strength, Today">
            <img src="/favicon.svg" alt="" width={28} height={28} />
            <span>Vital Strength</span>
          </NavLink>
          <nav aria-label="Main">
            <ul className="nav">
              {links.map((l) => (
                <li key={l.to}>
                  <NavLink to={l.to} end={l.end}>{l.label}</NavLink>
                </li>
              ))}
            </ul>
          </nav>
          <NavLink to="/account" className="nav-account">Account</NavLink>
        </div>
      </header>
      <main id="main" className="page" tabIndex={-1}>
        <Outlet />
      </main>
    </>
  );
}
