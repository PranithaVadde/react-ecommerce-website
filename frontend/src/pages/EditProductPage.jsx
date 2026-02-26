import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { getProduct, editProduct } from '../services/productService'
import api from '../services/api'

export default function EditProductPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [product, setProduct] = useState(null)
  const [categories, setCategories] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([
      getProduct(id),
      api.get('/products/seller')
    ]).then(([pRes, sellerRes]) => {
      setProduct(pRes.data)
      setCategories(sellerRes.data.categories || [])
    })
  }, [id])

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      await editProduct(id, new FormData(e.target))
      navigate('/product-management')
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to update product')
    }
  }

  if (!product) return <div className="site-section"><div className="container">Loading...</div></div>

  return (
    <div className="site-section">
      <div className="container">
        <div className="row justify-content-center">
          <div className="col-md-7">
            <h2 className="h3 mb-4">Edit Product</h2>
            {error && <div className="alert alert-danger">{error}</div>}
            <form onSubmit={handleSubmit} encType="multipart/form-data">
              <div className="form-group">
                <label>Product Name</label>
                <input name="product-name" className="form-control" defaultValue={product.name} required />
              </div>
              <div className="form-group">
                <label>Price</label>
                <input name="product-price" className="form-control" type="number" step="0.01" defaultValue={product.price} required />
              </div>
              <div className="form-group">
                <label>Amount</label>
                <input name="product-amount" className="form-control" type="number" defaultValue={product.amount} required />
              </div>
              <div className="form-group">
                <label>Description</label>
                <input name="product-description" className="form-control" defaultValue={product.description} required />
              </div>
              <div className="form-group">
                <label>Category</label>
                <select name="product-category" className="form-control" defaultValue={product.category?.id} required>
                  {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label>Current Image</label><br />
                {product.base64Image
                  ? <img src={`data:image/jpg;base64,${product.base64Image}`} alt={product.name} style={{ width: 100, height: 100, objectFit: 'cover', marginBottom: 8 }} />
                  : <div style={{ width: 100, height: 100, background: '#eee', marginBottom: 8 }}></div>
                }
              </div>
              <div className="form-group">
                <label>New Image (leave blank to keep current)</label>
                <input name="product-image" type="file" className="form-control-file" accept="image/*" />
              </div>
              <button type="submit" className="btn btn-primary mr-2">Save Changes</button>
              <button type="button" className="btn btn-secondary" onClick={() => navigate('/product-management')}>Cancel</button>
            </form>
          </div>
        </div>
      </div>
    </div>
  )
}
