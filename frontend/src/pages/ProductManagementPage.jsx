import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getSellerProducts, addProduct, deleteProduct } from '../services/productService'

export default function ProductManagementPage() {
  const [products, setProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [showModal, setShowModal] = useState(false)

  const load = () => getSellerProducts().then(res => {
    setProducts(res.data.products)
    setCategories(res.data.categories)
  })

  useEffect(() => { load() }, [])

  const handleAdd = async (e) => {
    e.preventDefault()
    await addProduct(new FormData(e.target))
    setShowModal(false)
    load()
  }

  const handleDelete = async (id) => {
    if (window.confirm('Remove this product?')) {
      await deleteProduct(id)
      load()
    }
  }

  return (
    <div className="site-section">
      <div className="container">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <h2 className="h3">Product Management</h2>
          <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ Add Product</button>
        </div>

        <table className="table table-bordered">
          <thead>
            <tr><th>Image</th><th>Name</th><th>Price</th><th>Category</th><th>Stock</th><th>Status</th><th>Actions</th></tr>
          </thead>
          <tbody>
            {products.map(p => (
              <tr key={p.id} style={p.deleted ? { opacity: 0.5 } : {}}>
                <td>
                  {p.base64Image
                    ? <img src={`data:image/jpg;base64,${p.base64Image}`} alt={p.name} style={{ width: 60, height: 60, objectFit: 'cover' }} />
                    : <div style={{ width: 60, height: 60, background: '#eee' }}></div>
                  }
                </td>
                <td>{p.name}</td>
                <td>${p.price?.toFixed(2)}</td>
                <td>{p.category?.name}</td>
                <td>{p.amount}</td>
                <td>{p.deleted ? 'Deleted' : 'Selling'}</td>
                <td>
                  <Link to={`/edit-product/${p.id}`} className="btn btn-sm btn-warning mr-2">Edit</Link>
                  {!p.deleted && <button className="btn btn-sm btn-danger" onClick={() => handleDelete(p.id)}>Delete</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        {/* Add Product Modal */}
        {showModal && (
          <div className="modal d-block" style={{ background: 'rgba(0,0,0,0.5)' }}>
            <div className="modal-dialog">
              <div className="modal-content">
                <div className="modal-header">
                  <h5 className="modal-title">Add Product</h5>
                  <button className="close" onClick={() => setShowModal(false)}>&times;</button>
                </div>
                <form onSubmit={handleAdd} encType="multipart/form-data">
                  <div className="modal-body">
                    {[
                      { name: 'product-name', label: 'Product Name' },
                      { name: 'product-price', label: 'Price', type: 'number', step: '0.01' },
                      { name: 'product-amount', label: 'Amount', type: 'number' },
                      { name: 'product-description', label: 'Description' },
                    ].map(f => (
                      <div className="form-group" key={f.name}>
                        <label>{f.label}</label>
                        <input name={f.name} className="form-control" type={f.type || 'text'} step={f.step} required />
                      </div>
                    ))}
                    <div className="form-group">
                      <label>Category</label>
                      <select name="product-category" className="form-control" required>
                        {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                      </select>
                    </div>
                    <div className="form-group">
                      <label>Product Image</label>
                      <input name="product-image" type="file" className="form-control-file" accept="image/*" required />
                    </div>
                  </div>
                  <div className="modal-footer">
                    <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                    <button type="submit" className="btn btn-primary">Add Product</button>
                  </div>
                </form>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
