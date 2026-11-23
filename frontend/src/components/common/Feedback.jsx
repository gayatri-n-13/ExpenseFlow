import { AlertCircle, RotateCcw } from 'lucide-react'
export function LoadingBlock({ label = 'Loading your workspace' }) { return <div className="loading-block"><span className="spinner spinner-dark"/><span>{label}</span></div> }
export function ErrorBlock({ message, onRetry }) { return <div className="error-block"><AlertCircle size={19}/><div><strong>We couldn’t load this view</strong><p>{message}</p>{onRetry && <button className="text-button" onClick={onRetry}><RotateCcw size={14}/> Try again</button>}</div></div> }
