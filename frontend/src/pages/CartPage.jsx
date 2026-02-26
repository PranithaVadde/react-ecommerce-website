import { useEffect } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'

export default function CartPage() {
  const { cartProducts, totalPrice, fetchCart, removeFromCart } = useCart()
  const { isLoggedIn } = useAuth()
  const navigate = useNavigate()

  useEffect(() => { if (isLoggedIn) fetchCart() }, [isLoggedIn])

  if (!isLoggedIn) return (
    <div className="container py-5 text-center">
      <p>Please <Link to="/login">log in</Link> to view your cart.</p>
    </div>
  )

  return (
    <div className="site-section">
      <div className="container">
        <div className="row mb-5">
          <div className="col-md-12">
            <div className="site-blocks-table">
              <table className="table table-bordered">
                <thead>
                  <tr>
                    <th className="product-thumbnail">Image</th>
                    <th>Product</th>
                    <th>Price</th>
                    <th>Quantity</th>
                    <th>Total</th>
                    <th>Remove</th>
                  </tr>
                </thead>
                <tbody>
                  {cartProducts.length === 0
                    ? <tr><td colSpan="6" className="text-center py-4">Your cart is empty. <Link to="/shop">Shop now</Link></td></tr>
                    : cartProducts.map(cp => (
                      <tr key={cp.product.id}>
                        <td className="product-thumbnail">
                          {cp.product.base64Image
                            ? <img src={`data:image/jpg;base64,${cp.product.base64Image}`} alt={cp.product.name} className="img-fluid" style={{ maxWidth: 80 }} />
                            : <div style={{ width: 80, height: 80, background: '#eee' }}></div>
                          }
                        </td>
                        <td><h2 className="h5 text-black">{cp.product.name}</h2></td>
                        <td>${cp.price?.toFixed(2)}</td>
                        <td>{cp.quantity}</td>
                        <td>${(cp.price * cp.quantity).toFixed(2)}</td>
                        <td>
                          <button className="btn btn-danger btn-sm" onClick={() => removeFromCart(cp.product.id)}>×</button>
                        </td>
                      </tr>
                    ))
                  }
                </tbody>
              </table>
            </div>
          </div>
        </div>

        {cartProducts.length > 0 && (
          <div className="row">
            <div className="col-md-6 ml-auto">
              <div className="border p-4 rounded">
                <h3 className="h5 text-black mb-4">Cart Total</h3>
                <div className="d-flex justify-content-between mb-3">
                  <span>Subtotal</span><span>${totalPrice.toFixed(2)}</span>
                </div>
                <div className="d-flex justify-content-between mb-5">
                  <span>Total</span><strong>${totalPrice.toFixed(2)}</strong>
                </div>
                <button className="btn btn-primary btn-lg btn-block" onClick={() => navigate('/checkout')}>
                  Proceed To Checkout
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
