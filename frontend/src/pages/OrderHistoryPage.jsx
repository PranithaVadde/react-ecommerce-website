import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getOrders } from '../services/orderService'

export default function OrderHistoryPage() {
  const [orders, setOrders] = useState([])

  useEffect(() => { getOrders().then(res => setOrders(res.data)) }, [])

  return (
    <div className="site-section">
      <div className="container">
        <h2 className="h3 mb-4">Order History</h2>
        <table className="table table-bordered">
          <thead>
            <tr><th>Order ID</th><th>Total</th><th>Date</th><th>Detail</th></tr>
          </thead>
          <tbody>
            {orders.length === 0
              ? <tr><td colSpan="4" className="text-center">No orders yet.</td></tr>
              : orders.map(o => (
                <tr key={o.id}>
                  <td>#{o.id}</td>
                  <td>${o.total?.toFixed(2)}</td>
                  <td>{o.date}</td>
                  <td><Link to={`/order-detail/${o.id}`} className="btn btn-sm btn-primary">View</Link></td>
                </tr>
              ))
            }
          </tbody>
        </table>
      </div>
    </div>
  )
}
