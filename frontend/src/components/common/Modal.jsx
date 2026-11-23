import { useEffect } from 'react'
import { X } from 'lucide-react'
export default function Modal({ title, children, onClose }) {
  useEffect(() => { const key = (event) => event.key === 'Escape' && onClose(); window.addEventListener('keydown', key); document.body.style.overflow = 'hidden'; return () => { window.removeEventListener('keydown', key); document.body.style.overflow = '' } }, [onClose])
  return <div className="modal-backdrop" onMouseDown={(e) => e.target === e.currentTarget && onClose()}><section className="modal" role="dialog" aria-modal="true" aria-labelledby="modal-title"><div className="modal-head"><h2 id="modal-title">{title}</h2><button className="icon-button" aria-label="Close" onClick={onClose}><X size={19}/></button></div>{children}</section></div>
}
