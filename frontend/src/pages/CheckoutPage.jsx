import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'
import { checkout } from '../services/orderService'

export default function CheckoutPage() {
  const { cartProducts, totalPrice, clearCart } = useCart()
  const { account } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({
    'first-name': account?.firstName || '',
    'last-name': account?.lastName || '',
    address: account?.address || '',
    email: account?.email || '',
    phone: account?.phone || '',
  })

  const handleChange = e => setForm({ ...form, [e.target.name]: e.target.value })

  const handleSubmit = async (e) => {
    e.preventDefault()
    await checkout(form)
    clearCart()
    navigate('/thankyou')
  }

  return (
    <div className="site-section">
      <div className="container">
        <div className="row">
          <div className="col-md-6 mb-5">
            <h2 className="h3 mb-3 text-black">Billing Details</h2>
            <form onSubmit={handleSubmit}>
              {[
                { name: 'first-name', label: 'First Name' },
                { name: 'last-name', label: 'Last Name' },
                { name: 'address', label: 'Address' },
                { name: 'email', label: 'Email' },
                { name: 'phone', label: 'Phone' },
              ].map(f => (
                <div className="form-group" key={f.name}>
                  <label>{f.label}</label>
                  <input
                    name={f.name}
                    className="form-control"
                    value={form[f.name]}
                    onChange={handleChange}
                    required
                  />
                </div>
              ))}
              <button type="submit" className="btn btn-primary py-3 px-5">Place Order</button>
            </form>
          </div>

          <div className="col-md-6">
            <div className="row mb-5">
              <div className="col-md-12">
                <h2 className="h3 mb-3 text-black">Your Order</h2>
                <table className="table site-block-order-table mb-5">
                  <thead>
                    <tr><th>Product</th><th>Total</th></tr>
                  </thead>
                  <tbody>
                    {cartProducts.map(cp => (
                      <tr key={cp.product.id}>
                        <td>{cp.product.name} <strong>× {cp.quantity}</strong></td>
                        <td>${(cp.price * cp.quantity).toFixed(2)}</td>
                      </tr>
                    ))}
                    <tr><td><strong>Order Total</strong></td><td><strong>${totalPrice.toFixed(2)}</strong></td></tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
