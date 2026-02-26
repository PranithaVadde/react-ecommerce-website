import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { getProduct } from '../services/productService'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'

export default function ProductDetailPage() {
  const { id } = useParams()
  const [product, setProduct] = useState(null)
  const [quantity, setQuantity] = useState(1)
  const [error, setError] = useState('')
  const { addToCart } = useCart()
  const { isLoggedIn } = useAuth()
  const navigate = useNavigate()

  useEffect(() => {
    getProduct(id).then(res => setProduct(res.data))
  }, [id])

  const handleAddToCart = async () => {
    if (!isLoggedIn) { navigate('/login'); return }
    if (quantity > product.amount) { setError('Not enough stock'); return }
    await addToCart(product.id, quantity)
    navigate('/cart')
  }

  if (!product) return <div className="container py-5 text-center">Loading...</div>

  return (
    <div className="site-section">
      <div className="container">
        <div className="row">
          <div className="col-md-6">
            {product.base64Image
              ? <img src={`data:image/jpg;base64,${product.base64Image}`} className="img-fluid" alt={product.name} />
              : <div className="bg-light" style={{ height: 400 }}></div>
            }
          </div>
          <div className="col-md-6">
            <h2 className="text-black">{product.name}</h2>
            <p>${product.price?.toFixed(2)}</p>
            <p>{product.description}</p>
            {product.amount < 5 && <p className="text-danger">Only {product.amount} left in stock!</p>}
            {error && <p className="text-danger">{error}</p>}
            <div className="input-group mb-3" style={{ maxWidth: 150 }}>
              <div className="input-group-prepend">
                <button className="btn btn-outline-primary js-btn-minus" type="button" onClick={() => setQuantity(q => Math.max(1, q - 1))}>−</button>
              </div>
              <input type="text" className="form-control text-center" value={quantity} readOnly />
              <div className="input-group-append">
                <button className="btn btn-outline-primary js-btn-plus" type="button" onClick={() => setQuantity(q => q + 1)}>+</button>
              </div>
            </div>
            <button
              className="btn btn-primary py-3 px-5"
              onClick={handleAddToCart}
              disabled={product.amount === 0}
            >
              {product.amount === 0 ? 'Out of Stock' : 'Add to Cart'}
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}
