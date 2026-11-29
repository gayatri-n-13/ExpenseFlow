import { useEffect, useMemo, useState } from 'react'
import { Activity, Mail, RefreshCw, TrendingUp, Wallet } from 'lucide-react'
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { useAuth } from '../context/AuthContext'
import { predictionService } from '../services/predictionService'
import { messageFromError } from '../services/api'
import { ErrorBlock } from '../components/common/Feedback'
import './Predictions.css'

const cash = value => new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 2 }).format(Number(value) || 0)

export default function Predictions() {
  const { user } = useAuth()
  const [prediction, setPrediction] = useState(null)
  const [loading, setLoading] = useState(false)
  const [pageLoading, setPageLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    if (!user?.userId) return
    predictionService.getLatest(user.userId).then(data => { if (active) setPrediction(data) })
      .catch(err => { if (err.response?.status !== 404 && active) setError(messageFromError(err)) })
      .finally(() => { if (active) setPageLoading(false) })
    return () => { active = false }
  }, [user?.userId])

  async function generate() {
    setLoading(true); setError('')
    try { setPrediction(await predictionService.generate(user.userId)) }
    catch (err) { setError(messageFromError(err)) }
    finally { setLoading(false) }
  }

  const chart = useMemo(() => (prediction?.monthlyPredictions || []).map(item => ({
    label: item.monthName?.slice(0, 3) || `M${item.month}`,
    amount: Number(item.predictedAmount) || 0
  })), [prediction])

  if (pageLoading) return <div className="prediction-empty"><span className="spinner"/> Loading your latest forecast…</div>
  return <div className="prediction-page">
    <div className="report-toolbar"><div className="report-period"><TrendingUp size={15}/> Next calendar year <span>·</span> Based on recorded expenses</div><button className="button button-primary" onClick={generate} disabled={loading}><RefreshCw size={15} className={loading ? 'spin' : ''}/>{loading ? 'Generating forecast…' : 'Predict Next Year'}</button></div>
    {error && <div className="prediction-error"><ErrorBlock message={error} onRetry={generate}/></div>}
    {loading && <div className="prediction-loading"><span className="spinner"/> Fetching expense history and calculating your estimates…</div>}
    {prediction ? <>
      <section className="prediction-hero"><div><div className="report-hero-label"><span/>ESTIMATED ANNUAL EXPENSE</div><div className="report-total">{cash(prediction.predictedAnnualTotal)}</div><p>Forecast for calendar year {prediction.predictionYear}</p></div><div className="report-hero-mark"><Wallet size={25}/></div><div className="report-hero-bottom"><span><Activity size={14}/> {prediction.algorithmUsed}</span><span>Generated {new Date(prediction.generatedAt).toLocaleString()}</span></div></section>
      <div className="panel prediction-chart-panel"><div className="panel-heading"><div><h3>Monthly forecast</h3><p>Estimated expense totals by month.</p></div><span className="panel-period"><span/> {prediction.predictionYear}</span></div><div className="chart-area"><ResponsiveContainer width="100%" height="100%"><AreaChart data={chart} margin={{ top: 10, right: 6, left: -16, bottom: 0 }}><defs><linearGradient id="predictionFill" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stopColor="#ec4899" stopOpacity={0.18}/><stop offset="95%" stopColor="#ec4899" stopOpacity={0}/></linearGradient></defs><CartesianGrid vertical={false} stroke="#eef0f4" strokeDasharray="3 5"/><XAxis dataKey="label" axisLine={false} tickLine={false} tick={{ fill: '#9aa1ae', fontSize: 11 }} dy={10}/><YAxis axisLine={false} tickLine={false} tick={{ fill: '#9aa1ae', fontSize: 11 }} tickFormatter={v => `$${v}`} width={48}/><Tooltip formatter={value => [cash(value), 'Estimated']} contentStyle={{ border: '1px solid #eceef2', borderRadius: 12, fontSize: 12 }}/><Area type="monotone" dataKey="amount" stroke="#ec4899" strokeWidth={2.5} fill="url(#predictionFill)" activeDot={{ r: 5 }}/></AreaChart></ResponsiveContainer></div></div>
      <section className="panel prediction-table-panel"><div className="panel-heading"><div><h3>Monthly estimates</h3><p>Twelve estimated values for the year.</p></div></div><div className="table-wrap"><table className="data-table"><thead><tr><th>MONTH</th><th className="align-right">ESTIMATED EXPENSE</th></tr></thead><tbody>{prediction.monthlyPredictions.map(item => <tr key={item.month}><td>{item.monthName}</td><td className="align-right amount-cell">{cash(item.predictedAmount)}</td></tr>)}</tbody><tfoot><tr><td>Estimated annual total</td><td className="align-right amount-cell">{cash(prediction.predictedAnnualTotal)}</td></tr></tfoot></table></div></section>
      <div className={`prediction-email ${prediction.emailDeliveryStatus === 'SENT' ? 'email-success' : prediction.emailDeliveryStatus === 'FAILED' ? 'email-failed' : ''}`}><Mail size={17}/><span><strong>{prediction.emailDeliveryStatus === 'SENT' ? 'Email delivered' : prediction.emailDeliveryStatus === 'FAILED' ? 'Email not delivered' : 'Email report not sent'}</strong>{prediction.emailDeliveryMessage}</span></div>
      <div className="report-footnote"><span><Activity size={16}/></span><p><strong>These are estimates, not guarantees.</strong> The forecast uses historical monthly totals available at generation time. Missing calendar months in the historical series count as zero recorded spending; actual future expenses may differ.</p></div>
    </> : !error && <div className="panel prediction-empty"><span className="prediction-empty-icon"><TrendingUp size={22}/></span><h3>No forecast generated yet</h3><p>Generate a forecast to estimate expenses for the next calendar year and receive the report by email.</p><button className="button button-primary" onClick={generate} disabled={loading}>Predict Next Year</button></div>}
  </div>
}
