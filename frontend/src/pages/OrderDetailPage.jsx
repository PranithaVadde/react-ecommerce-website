import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { getOrderDetail } from '../services/orderService'

export default function OrderDetailPage() {
  const { id } = useParams()
  const [items, setItems] = useState([])

  useEffect(() => { getOrderDetail(id).then(res => setItems(res.data)) }, [id])

  return (
    <div className="site-section">
      <div className="container">
        <h2 className="h3 mb-4">Order #{id} Detail</h2>
        <table className="table table-bordered">
          <thead>
            <tr><th>Product</th><th>Quantity</th><th>Unit Price</th><th>Total</th></tr>
          </thead>
          <tbody>
            {items.map((item, i) => (
              <tr key={i}>
                <td>{item.product?.name}</td>
                <td>{item.quantity}</td>
                <td>${item.price?.toFixed(2)}</td>
                <td>${(item.price * item.quantity).toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
