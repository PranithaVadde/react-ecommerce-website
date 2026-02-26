import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import api from '../services/api'

export default function ProfilePage() {
  const { account, login } = useAuth()
  const [success, setSuccess] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    const fd = new FormData(e.target)
    await api.put('/profile', fd)
    const res = await api.get('/profile')
    login(res.data)
    setSuccess(true)
  }

  return (
    <div className="site-section">
      <div className="container">
        <div className="row">
          <div className="col-md-3 text-center mb-4">
            <img
              src={account?.base64Image ? `data:image/jpg;base64,${account.base64Image}` : '/static/images/blank_avatar.png'}
              alt="avatar" className="img-fluid" style={{ borderRadius: '50%', maxWidth: 150 }}
            />
            <h4 className="mt-3">{account?.username}</h4>
          </div>
          <div className="col-md-9">
            <h2 className="h3 mb-3">Edit Profile</h2>
            {success && <div className="alert alert-success">Profile updated!</div>}
            <form onSubmit={handleSubmit} encType="multipart/form-data">
              {[
                { name: 'first-name', label: 'First Name', val: account?.firstName },
                { name: 'last-name', label: 'Last Name', val: account?.lastName },
                { name: 'address', label: 'Address', val: account?.address },
                { name: 'email', label: 'Email', val: account?.email },
                { name: 'phone', label: 'Phone', val: account?.phone },
              ].map(f => (
                <div className="form-group" key={f.name}>
                  <label>{f.label}</label>
                  <input name={f.name} className="form-control" defaultValue={f.val || ''} />
                </div>
              ))}
              <div className="form-group">
                <label>Profile Image</label>
                <input name="profile-image" type="file" className="form-control-file" accept="image/*" />
              </div>
              <button type="submit" className="btn btn-primary">Save Changes</button>
            </form>
          </div>
        </div>
      </div>
    </div>
  )
}
