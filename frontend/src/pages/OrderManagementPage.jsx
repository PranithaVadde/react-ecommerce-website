import { useEffect, useState } from 'react'
import { getSellerOrders } from '../services/orderService'

export default function OrderManagementPage() {
  const [items, setItems] = useState([])

  useEffect(() => { getSellerOrders().then(res => setItems(res.data)) }, [])

  return (
    <div className="site-section">
      <div className="container">
        <h2 className="h3 mb-4">Order Management</h2>
        <table className="table table-bordered">
          <thead>
            <tr>
              <th>Image</th>
              <th>Product</th>
              <th>Quantity</th>
              <th>Unit Price</th>
              <th>Subtotal</th>
            </tr>
          </thead>
          <tbody>
            {items.length === 0
              ? <tr><td colSpan="5" className="text-center">No orders yet.</td></tr>
              : items.map((item, i) => (
                <tr key={i}>
                  <td>
                    {item.product?.base64Image
                      ? <img src={`data:image/jpg;base64,${item.product.base64Image}`} alt={item.product.name} style={{ width: 50, height: 50, objectFit: 'cover' }} />
                      : <div style={{ width: 50, height: 50, background: '#eee' }}></div>
                    }
                  </td>
                  <td>{item.product?.name}</td>
                  <td>{item.quantity}</td>
                  <td>${item.price?.toFixed(2)}</td>
                  <td>${(item.price * item.quantity).toFixed(2)}</td>
                </tr>
              ))
            }
          </tbody>
        </table>
      </div>
    </div>
  )
}
