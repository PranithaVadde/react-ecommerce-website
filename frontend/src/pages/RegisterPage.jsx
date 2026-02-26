import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { register } from '../services/authService'

export default function RegisterPage() {
  const [error, setError] = useState('')
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    const fd = new FormData(e.target)
    try {
      await register(fd)
      navigate('/login')
    } catch (err) {
      setError(err.response?.data?.error || 'Registration failed')
    }
  }

  return (
    <div className="site-section">
      <div className="container">
        <div className="row justify-content-center">
          <div className="col-md-5">
            <h2 className="h3 mb-3 text-black">Register</h2>
            {error && <div className="alert alert-danger">{error}</div>}
            <form onSubmit={handleSubmit} encType="multipart/form-data">
              <div className="form-group">
                <label>Username</label>
                <input name="username" className="form-control" required />
              </div>
              <div className="form-group">
                <label>Password</label>
                <input name="password" type="password" className="form-control" required />
              </div>
              <div className="form-group">
                <label>Repeat Password</label>
                <input name="repeat-password" type="password" className="form-control" required />
              </div>
              <div className="form-group">
                <label>Profile Image</label>
                <input name="profile-image" type="file" className="form-control-file" accept="image/*" />
              </div>
              <button type="submit" className="btn btn-primary py-3 px-5">Register</button>
              <p className="mt-3">Already have an account? <Link to="/login">Login</Link></p>
            </form>
          </div>
        </div>
      </div>
    </div>
  )
}
