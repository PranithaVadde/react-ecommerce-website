import { Link } from 'react-router-dom'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'
import { useNavigate } from 'react-router-dom'

export default function ProductCard({ product }) {
  const { addToCart } = useCart()
  const { isLoggedIn } = useAuth()
  const navigate = useNavigate()

  const handleAddToCart = async (e) => {
    e.preventDefault()
    if (!isLoggedIn) { navigate('/login'); return }
    await addToCart(product.id, 1)
    navigate('/cart')
  }

  return (
    <div className="col-sm-6 col-lg-4 mb-4">
      <div className="block-4 text-center border">
        <figure className="block-4-image">
          <Link to={`/product/${product.id}`}>
            {product.base64Image
              ? <img src={`data:image/jpg;base64,${product.base64Image}`} alt={product.name} className="img-fluid" />
              : <div style={{ height: 200, background: '#eee', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>No image</div>
            }
          </Link>
        </figure>
        <div className="block-4-text p-4">
          <h3><Link to={`/product/${product.id}`}>{product.name}</Link></h3>
          <p className="mb-0">{product.category?.name}</p>
          <p className="text-primary font-weight-bold">${product.price?.toFixed(2)}</p>
          <button className="btn btn-sm btn-primary" onClick={handleAddToCart}>Add to cart</button>
        </div>
      </div>
    </div>
  )
}
