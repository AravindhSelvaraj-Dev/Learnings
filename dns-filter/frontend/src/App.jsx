import { NavLink, Route, Routes } from 'react-router-dom'
import Overview from './pages/Overview.jsx'
import QueryLog from './pages/QueryLog.jsx'
import Lists from './pages/Lists.jsx'
import Detections from './pages/Detections.jsx'

export default function App() {
  return (
    <>
      <header className="topbar">
        <strong>DNS Filter</strong>
        <nav>
          <NavLink to="/">Overview</NavLink>
          <NavLink to="/queries">Query log</NavLink>
          <NavLink to="/lists">Lists</NavLink>
          <NavLink to="/detections">ML detections</NavLink>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Overview />} />
          <Route path="/queries" element={<QueryLog />} />
          <Route path="/lists" element={<Lists />} />
          <Route path="/detections" element={<Detections />} />
          <Route path="*" element={<p>Page not found.</p>} />
        </Routes>
      </main>
    </>
  )
}
