import { useEffect, useState } from 'react'
import { Activity, AtSign, CalendarDays, Fingerprint, Mail, Save, ShieldCheck, UserRound } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { authService } from '../services/authService'
import { messageFromError } from '../services/api'

export default function Profile() {
  const { user } = useAuth()
  const [email, setEmail] = useState('')
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    authService.getProfile(user.userId).then(profile => { if (active) setEmail(profile.email || '') })
      .catch(err => { if (active) setError(messageFromError(err)) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [user?.userId])

  async function saveEmail(event) {
    event.preventDefault(); setError(''); setMessage('')
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) { setError('Enter a valid email address.'); return }
    setSaving(true)
    try { const profile = await authService.updateProfile(user.userId, { email: email.trim() }); setEmail(profile.email); setMessage('Your registered email address has been updated.') }
    catch (err) { setError(messageFromError(err)) }
    finally { setSaving(false) }
  }

  return <div className="settings-layout"><section className="panel profile-card"><div className="profile-cover"><div className="profile-orb orb-one"/><div className="profile-orb orb-two"/></div><div className="profile-main"><div className="profile-avatar">{(user?.username || 'U').slice(0,1).toUpperCase()}</div><div className="profile-name"><h2>{user?.username}</h2><span><i/> Personal account</span></div></div><div className="profile-details"><div className="profile-detail"><span className="detail-icon"><AtSign size={17}/></span><div><small>USERNAME</small><strong>{user?.username}</strong></div></div><div className="profile-detail"><span className="detail-icon"><Fingerprint size={17}/></span><div><small>ACCOUNT ID</small><strong>{user?.userId}</strong></div></div><div className="profile-detail"><span className="detail-icon"><ShieldCheck size={17}/></span><div><small>SECURITY</small><strong>JWT secured session</strong></div></div><div className="profile-detail"><span className="detail-icon"><CalendarDays size={17}/></span><div><small>PROFILE</small><strong>Created with ExpenseFlow</strong></div></div></div></section><aside className="profile-aside"><div className="panel profile-note"><div className="profile-note-icon"><Mail size={19}/></div><h3>Forecast email address</h3><p>Expense Prediction sends reports to the email address registered to your account.</p><form className="form-stack" onSubmit={saveEmail}><label>Email address<div className="input-wrap"><input type="email" autoComplete="email" value={email} onChange={event => setEmail(event.target.value)} placeholder={loading ? 'Loading…' : 'you@example.com'} disabled={loading}/></div></label>{error && <div className="form-alert error-alert">{error}</div>}{message && <div className="form-alert success-alert">{message}</div>}<button className="button button-primary" type="submit" disabled={loading || saving}><Save size={14}/>{saving ? 'Saving…' : 'Save email'}</button></form><div className="profile-note-divider"/><span><ShieldCheck size={14}/> Only your authenticated account can update this.</span></div><div className="profile-scope"><UserRound size={16}/><span>Your email is used only for reports you explicitly request.</span></div></aside></div>
}
