import { useState } from 'react'

export default function ContactPage() {
  const [sent, setSent] = useState(false)

  const handleSubmit = (e) => {
    e.preventDefault()
    setSent(true)
  }

  return (
    <div className="site-section">
      <div className="container">
        <div className="row justify-content-center">
          <div className="col-md-7">
            <h2 className="h3 mb-4">Contact Us</h2>
            {sent
              ? <div className="alert alert-success">Thank you! Your message has been sent.</div>
              : (
                <form onSubmit={handleSubmit}>
                  <div className="form-group">
                    <label>Your Name</label>
                    <input className="form-control" required />
                  </div>
                  <div className="form-group">
                    <label>Email</label>
                    <input type="email" className="form-control" required />
                  </div>
                  <div className="form-group">
                    <label>Subject</label>
                    <input className="form-control" required />
                  </div>
                  <div className="form-group">
                    <label>Message</label>
                    <textarea className="form-control" rows="5" required></textarea>
                  </div>
                  <button type="submit" className="btn btn-primary">Send Message</button>
                </form>
              )
            }
          </div>
          <div className="col-md-5">
            <div className="p-4 bg-light rounded">
              <h5>Get in Touch</h5>
              <p><strong>Address:</strong> 123 Commerce St, City</p>
              <p><strong>Phone:</strong> +1 (555) 123-4567</p>
              <p><strong>Email:</strong> support@shop.com</p>
              <p><strong>Hours:</strong> Mon–Fri, 9am–6pm</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
