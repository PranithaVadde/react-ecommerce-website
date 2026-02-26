import { useEffect, useState } from 'react'
import { useSearchParams, Link } from 'react-router-dom'
import { getProducts } from '../services/productService'
import ProductCard from '../components/ProductCard'

export default function ShopPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const [products, setProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [totalPages, setTotalPages] = useState(1)

  const page = parseInt(searchParams.get('page') || '1')
  const keyword = searchParams.get('keyword') || ''
  const categoryId = searchParams.get('categoryId')

  useEffect(() => {
    getProducts(page, keyword, categoryId).then(res => {
      setProducts(res.data.products)
      setCategories(res.data.categories)
      setTotalPages(res.data.totalPages)
    })
  }, [page, keyword, categoryId])

  return (
    <div className="site-section">
      <div className="container">
        <div className="row">
          {/* Sidebar */}
          <div className="col-md-3 order-1 mb-5 mb-md-0">
            <div className="border p-4 rounded">
              <h3 className="mb-3 h6 text-uppercase text-black d-block">Categories</h3>
              <ul className="list-unstyled mb-0">
                <li className="mb-1">
                  <Link to="/shop" className={!categoryId ? 'text-primary font-weight-bold' : ''}>
                    All <span className="badge badge-primary badge-pill float-right text-white">{products.length}</span>
                  </Link>
                </li>
                {categories.map(c => (
                  <li key={c.id} className="mb-1">
                    <Link
                      to={`/shop?categoryId=${c.id}`}
                      className={String(categoryId) === String(c.id) ? 'text-primary font-weight-bold' : ''}
                    >
                      {c.name}
                      <span className="badge badge-primary badge-pill float-right text-white">{c.totalCategoryProduct}</span>
                    </Link>
                  </li>
                ))}
              </ul>
            </div>
          </div>

          {/* Products */}
          <div className="col-md-9 order-2">
            {keyword && <p className="mb-3">Search results for: <strong>{keyword}</strong></p>}
            <div className="row">
              {products.length === 0
                ? <div className="col-12 text-center py-5"><p>No products found.</p></div>
                : products.map(p => <ProductCard key={p.id} product={p} />)
              }
            </div>

            {/* Pagination (only for non-filtered views) */}
            {!keyword && !categoryId && totalPages > 1 && (
              <div className="row mt-5">
                <div className="col-md-12 text-center">
                  <div className="site-block-27">
                    <ul>
                      {page > 1 && <li><Link to={`/shop?page=${page - 1}`}>&lt;</Link></li>}
                      {Array.from({ length: totalPages }, (_, i) => i + 1).map(p => (
                        <li key={p} className={p === page ? 'active' : ''}>
                          <Link to={`/shop?page=${p}`}>{p}</Link>
                        </li>
                      ))}
                      {page < totalPages && <li><Link to={`/shop?page=${page + 1}`}>&gt;</Link></li>}
                    </ul>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
