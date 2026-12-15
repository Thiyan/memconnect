import { useEffect, useState } from 'react'
import './App.css'

type Health = { status: string; service: string }

const modules = [
  { title: 'Knowledge Base', text: 'Trusted care guides for everyday situations.' },
  { title: 'Community', text: 'Ask questions and share experiences with other caregivers.' },
  { title: 'Find Help', text: 'Doctors, care centres and emergency contacts near you.' },
]

function App() {
  const [health, setHealth] = useState<Health | null>(null)
  const [error, setError] = useState(false)

  useEffect(() => {
    fetch(`${import.meta.env.VITE_API_URL ?? ''}/api/v1/health`)
      .then((res) => (res.ok ? res.json() : Promise.reject(res.status)))
      .then(setHealth)
      .catch(() => setError(true))
  }, [])

  return (
    <div className="app">
      <header className="header">
        <h1>MemConnect</h1>
        <p>Support and community for people affected by dementia</p>
      </header>

      <main>
        <ul className="tiles">
          {modules.map((m) => (
            <li key={m.title} className="tile">
              <h2>{m.title}</h2>
              <p>{m.text}</p>
            </li>
          ))}
        </ul>

        <p className="status" role="status">
          Backend:{' '}
          {health ? `${health.status} (${health.service})` : error ? 'not reachable' : 'checking…'}
        </p>
      </main>
    </div>
  )
}

export default App
