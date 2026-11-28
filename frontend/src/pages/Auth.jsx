import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Activity, ArrowLeft, ArrowRight, Eye, EyeOff, ShieldCheck } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { messageFromError } from '../services/api'

export default function Auth({ mode = 'login' }) {
  const isRegister = mode === 'register'
  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [visible, setVisible] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const { login, register } = useAuth()
  const navigate = useNavigate()

  async function submit(event) {
    event.preventDefault(); setError(''); setSuccess('')
    if (username.trim().length < 3) return setError('Username must contain at least 3 characters.')
    if (isRegister && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) return setError('Enter a valid email address.')
    if (password.length < 6) return setError('Password must contain at least 6 characters.')
    if (isRegister && password !== confirm) return setError('Those passwords do not match.')
    setLoading(true)
    try {
      if (isRegister) { await register(username.trim(), password, email.trim()); setSuccess('Your account is ready. Sign in with your new credentials.'); setTimeout(() => navigate('/login'), 900) }
      else { await login(username.trim(), password); navigate('/') }
    } catch (e) { setError(messageFromError(e)) } finally { setLoading(false) }
  }

  return <div className="auth-page"><div className="auth-visual"><div className="auth-brand"><div className="brand-mark"><Activity size={19}/></div><span>expense<span className="brand-light">flow</span></span></div><div className="auth-visual-content"><div className="auth-orbit"><div className="orbit-ring ring-one"/><div className="orbit-ring ring-two"/><div className="orbit-center"><Activity size={34}/></div><div className="orbit-float float-one">↗</div><div className="orbit-float float-two">⌁</div></div><p className="auth-kicker">CLARITY LOOKS GOOD ON YOU</p><h2>More life.<br/><em>Less money stress.</em></h2><p className="auth-subtitle">A calmer way to understand your spending and feel good about where it goes.</p><div className="auth-trust"><ShieldCheck size={16}/> Private by design <span>·</span> Made for everyday life</div></div><div className="auth-footer">© 2025 ExpenseFlow <span>Thoughtfully built for your financial wellbeing.</span></div></div>
    <section className="auth-panel"><div className="auth-panel-top"><Link to="/login" className="back-link"><ArrowLeft size={15}/> Back to ExpenseFlow</Link><span>Already have an account? <Link to={isRegister ? '/login' : '/register'}>{isRegister ? 'Sign in' : 'Create account'}</Link></span></div><div className="auth-form-wrap"><div className="mobile-auth-mark"><div className="brand-mark"><Activity size={18}/></div></div><div className="auth-eyebrow">{isRegister ? 'A FRESH START' : 'WELCOME BACK'}</div><h1>{isRegister ? 'Create your account' : 'Good to see you.'}</h1><p className="auth-intro">{isRegister ? 'A little more clarity starts right here.' : 'Sign in to pick up where you left off.'}</p>
      <form onSubmit={submit} className="auth-form" noValidate><label>Username<div className="input-wrap"><input autoComplete="username" value={username} onChange={e => setUsername(e.target.value)} placeholder="Choose a username" required minLength={3}/></div></label>{isRegister && <label>Email address<div className="input-wrap"><input type="email" autoComplete="email" value={email} onChange={e => setEmail(e.target.value)} placeholder="you@example.com" required/></div></label>}<label>Password<div className="input-wrap"><input autoComplete={isRegister ? 'new-password' : 'current-password'} type={visible ? 'text' : 'password'} value={password} onChange={e => setPassword(e.target.value)} placeholder="Enter your password" required minLength={6}/><button className="field-action" type="button" aria-label={visible ? 'Hide password' : 'Show password'} onClick={() => setVisible(!visible)}>{visible ? <EyeOff size={17}/> : <Eye size={17}/>}</button></div></label>{isRegister && <label>Confirm password<div className="input-wrap"><input autoComplete="new-password" type={visible ? 'text' : 'password'} value={confirm} onChange={e => setConfirm(e.target.value)} placeholder="Enter your password again" required/></div></label>}{error && <div className="form-alert error-alert">{error}</div>}{success && <div className="form-alert success-alert">{success}</div>}<button className="button button-primary auth-submit" disabled={loading}>{loading ? <span className="spinner"/> : <>{isRegister ? 'Create account' : 'Sign in'}<ArrowRight size={17}/></>}</button></form><div className="auth-privacy"><ShieldCheck size={16}/><span>Your information is protected with secure, token-based access.</span></div></div><div className="auth-panel-footer">By continuing, you agree to use ExpenseFlow responsibly.</div></section></div>
}
