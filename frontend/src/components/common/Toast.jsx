import { useEffect } from 'react'
import { CheckCircle2, CircleAlert, X } from 'lucide-react'
export default function Toast({ toast, onClose }) {
  useEffect(() => { if (!toast) return undefined; const id = setTimeout(onClose, 3800); return () => clearTimeout(id) }, [toast, onClose])
  if (!toast) return null
  const Icon = toast.type === 'error' ? CircleAlert : CheckCircle2
  return <div className={`toast ${toast.type || 'success'}`} role="status"><Icon size={18}/><span>{toast.message}</span><button aria-label="Dismiss notification" onClick={onClose}><X size={16}/></button></div>
}
