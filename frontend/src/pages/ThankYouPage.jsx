import { Link } from 'react-router-dom'

export default function ThankYouPage() {
  return (
    <div className="site-section">
      <div className="container text-center">
        <div style={{ maxWidth: 500, margin: '0 auto', padding: '60px 0' }}>
          <div style={{ fontSize: 64 }}>✓</div>
          <h2 className="h3 mb-3">Thank You for Your Order!</h2>
          <p className="text-muted mb-4">Your order has been placed successfully. You will receive a confirmation shortly.</p>
          <Link to="/order-history" className="btn btn-primary mr-2">View Orders</Link>
          <Link to="/shop" className="btn btn-outline-primary">Continue Shopping</Link>
        </div>
      </div>
    </div>
  )
}
