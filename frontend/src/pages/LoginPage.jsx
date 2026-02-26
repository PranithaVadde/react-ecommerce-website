import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { login as apiLogin } from '../services/authService'
import { useAuth } from '../context/AuthContext'

export default function LoginPage() {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [rememberMe, setRememberMe] = useState(false)
  const [error, setError] = useState('')
  const { login } = useAuth()
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      const res = await apiLogin(username, password, rememberMe)
      login(res.data)
      navigate('/')
    } catch {
      setError('Wrong username or password!')
    }
  }

  return (
    <div className="site-section">
      <div className="container">
        <div className="row justify-content-center">
          <div className="col-md-5">
            <h2 className="h3 mb-3 text-black">Login</h2>
            {error && <div className="alert alert-danger">{error}</div>}
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Username</label>
                <input className="form-control" value={username} onChange={e => setUsername(e.target.value)} required />
              </div>
              <div className="form-group">
                <label>Password</label>
                <input type="password" className="form-control" value={password} onChange={e => setPassword(e.target.value)} required />
              </div>
              <div className="form-group">
                <label><input type="checkbox" checked={rememberMe} onChange={e => setRememberMe(e.target.checked)} /> Remember me</label>
              </div>
              <button type="submit" className="btn btn-primary py-3 px-5">Log In</button>
              <p className="mt-3">Don't have an account? <Link to="/register">Register</Link></p>
            </form>
          </div>
        </div>
      </div>
    </div>
  )
}
