
import { useNavigate } from 'react-router-dom'
import { Activity, ArrowRight, LogIn } from 'lucide-react'
import './Landing.css'

export default function Landing() {
  const navigate = useNavigate()

  return (
    <main className="landing-page">
      <div className="landing-overlay" />

      <nav className="landing-nav">
        <div className="landing-logo">
          <Activity size={25} />
          <span>expenseflow</span>
        </div>

        <button
          className="login-link"
          onClick={() => navigate('/login')}
        >
          <LogIn size={17} />
          Log in
        </button>
      </nav>

      <section className="landing-content">
        <span className="landing-eyebrow">
          YOUR MONEY. YOUR JOURNEY.
        </span>

        <h1>
          More life.
          <br />
          <span>Less money stress.</span>
        </h1>

        <p className="landing-quote">
          "A little clarity today creates a better tomorrow."
        </p>

        <p className="landing-description">
          Take control of your expenses, understand your habits,
          and make room for the things that matter.
        </p>

        <button
          className="get-started-btn"
          onClick={() => navigate('/register')}
        >
          Get Started <ArrowRight size={19} />
        </button>

        <p className="landing-caption">
          Your money. Your goals. Your future.
        </p>
      </section>
    </main>
  )
}
