
import { Navigate, Route, Routes, useLocation } from 'react-router-dom'
import { useAuth } from './context/AuthContext'
import Shell from './components/layout/Shell'
import Landing from './pages/Landing'
import Auth from './pages/Auth'
import Dashboard from './pages/Dashboard'
import Expenses from './pages/Expenses'
import Categories from './pages/Categories'
import Reports from './pages/Reports'
import Profile from './pages/Profile'
import Settings from './pages/Settings'
import Predictions from './pages/Predictions'

function Protected({ children }) {
  const { token, user } = useAuth()
  const location = useLocation()

  return token && user?.userId != null
    ? children
    : <Navigate to="/login" replace state={{ from: location.pathname }} />
}

function PrivatePage({ children }) {
  return (
    <Protected>
      <Shell>{children}</Shell>
    </Protected>
  )
}

export default function App() {
  const { token, user } = useAuth()
  const signedIn = Boolean(token && user?.userId != null)

  return (
    <Routes>
      <Route
        path="/"
        element={signedIn ? <Navigate to="/dashboard" replace /> : <Landing />}
      />

      <Route
        path="/login"
        element={signedIn ? <Navigate to="/dashboard" replace /> : <Auth />}
      />

      <Route
        path="/register"
        element={signedIn ? <Navigate to="/dashboard" replace /> : <Auth mode="register" />}
      />

      <Route path="/dashboard" element={<PrivatePage><Dashboard /></PrivatePage>} />
      <Route path="/expenses" element={<PrivatePage><Expenses /></PrivatePage>} />
      <Route path="/categories" element={<PrivatePage><Categories /></PrivatePage>} />
      <Route path="/reports" element={<PrivatePage><Reports /></PrivatePage>} />
      <Route path="/predictions" element={<PrivatePage><Predictions /></PrivatePage>} />
      <Route path="/profile" element={<PrivatePage><Profile /></PrivatePage>} />
      <Route path="/settings" element={<PrivatePage><Settings /></PrivatePage>} />

      <Route
        path="*"
        element={<Navigate to={signedIn ? '/dashboard' : '/'} replace />}
      />
    </Routes>
  )
}
