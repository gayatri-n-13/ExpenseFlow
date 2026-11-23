
import { useMemo, useState } from 'react'
import {
  ArrowRight,
  Layers3,
  Plus,
  Search,
  Tag,
  Utensils,
  X
} from 'lucide-react'

import Modal from '../components/common/Modal'
import Toast from '../components/common/Toast'
import {
  ErrorBlock,
  LoadingBlock
} from '../components/common/Feedback'

import useWorkspaceData from '../hooks/useWorkspaceData'
import { categoryService } from '../services/categoryService'
import { messageFromError } from '../services/api'
import { money } from '../utils/format'

const icons = [Utensils, Layers3, Tag]

function CategoryForm({ close, save }) {
  const [name, setName] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function submit(e) {
    e.preventDefault()

    const trimmedName = name.trim()

    if (!trimmedName) {
      setError('Please enter a category name.')
      return
    }

    setBusy(true)
    setError('')

    try {
      await categoryService.create({ name: trimmedName })
      await save()
      close()
    } catch (err) {
      setError(messageFromError(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <Modal title="Create a category" onClose={close}>
      <form className="form-stack" onSubmit={submit}>
        <p className="modal-intro">
          Give a kind of spending a name that feels natural to you.
        </p>

        <label>
          Category name
          <input
            autoFocus
            value={name}
            onChange={e => setName(e.target.value)}
            placeholder="e.g. Home, wellness, coffee"
            required
            maxLength={60}
          />
        </label>

        {error && (
          <div className="form-alert error-alert">
            {error}
          </div>
        )}

        <div className="modal-actions">
          <button
            type="button"
            className="button button-quiet"
            onClick={close}
          >
            Cancel
          </button>

          <button
            className="button button-primary"
            disabled={busy}
          >
            {busy ? <span className="spinner" /> : 'Create category'}
          </button>
        </div>
      </form>
    </Modal>
  )
}

export default function Categories() {
  const {
    categories,
    expenses,
    loading,
    error,
    refresh
  } = useWorkspaceData()

  const [search, setSearch] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [toast, setToast] = useState(null)
  const [localError, setLocalError] = useState('')

  // Safely handle unexpected or null API records.
  const safeCategories = useMemo(() => {
    if (!Array.isArray(categories)) return []

    return categories.filter(category =>
      category &&
      typeof category === 'object' &&
      typeof category.name === 'string' &&
      category.name.trim().length > 0
    )
  }, [categories])

  const safeExpenses = useMemo(() => {
    if (!Array.isArray(expenses)) return []

    return expenses.filter(expense =>
      expense && typeof expense === 'object'
    )
  }, [expenses])

  const filtered = useMemo(() => {
    const query = search.trim().toLowerCase()

    return safeCategories.filter(category =>
      category.name.toLowerCase().includes(query)
    )
  }, [safeCategories, search])

  function spend(categoryId) {
    return safeExpenses
      .filter(expense =>
        Number(expense.categoryId) === Number(categoryId)
      )
      .reduce(
        (total, expense) => total + Number(expense.amount || 0),
        0
      )
  }

  async function save() {
    setLocalError('')

    try {
      await refresh()

      setToast({
        message: 'Category created successfully.'
      })
    } catch (err) {
      setLocalError(messageFromError(err))
    }
  }

  const maximumSpend = Math.max(
    ...safeCategories.map(category => spend(category.categoryId)),
    1
  )

  return (
    <>
      {toast && (
        <Toast
          toast={toast}
          onClose={() => setToast(null)}
        />
      )}

      <div className="category-intro">
        <div>
          <span className="eyebrow">
            <span className="eyebrow-dot" />
            A PLACE FOR EVERYTHING
          </span>

          <p>Small labels. A much clearer picture.</p>
        </div>

        <button
          className="button button-primary"
          onClick={() => setShowForm(true)}
        >
          <Plus size={17} />
          New category
        </button>
      </div>

      <div className="page-toolbar category-searchbar">
        <div className="search-box">
          <Search size={17} />

          <input
            placeholder="Find a category…"
            value={search}
            onChange={e => setSearch(e.target.value)}
          />

          {search && (
            <button
              aria-label="Clear search"
              onClick={() => setSearch('')}
            >
              <X size={15} />
            </button>
          )}
        </div>

        <div className="result-count">
          {safeCategories.length}{' '}
          {safeCategories.length === 1 ? 'category' : 'categories'}
        </div>
      </div>

      {(error || localError) ? (
        <ErrorBlock
          message={error || localError}
          onRetry={refresh}
        />
      ) : loading ? (
        <LoadingBlock label="Loading categories" />
      ) : filtered.length > 0 ? (
        <div className="category-grid">
          {filtered.map((category, index) => {
            const Icon = icons[index % icons.length]

            const expenseCount = safeExpenses.filter(expense =>
              Number(expense.categoryId) === Number(category.categoryId)
            ).length

            const categorySpend = spend(category.categoryId)

            const progress = Math.min(
              (categorySpend / maximumSpend) * 100,
              100
            )

            return (
              <article
                className="category-card"
                key={category.categoryId ?? `${category.name}-${index}`}
              >
                <div className={`category-card-icon category-color-${index % 4}`}>
                  <Icon size={19} />
                </div>

                <div className="category-card-top">
                  <span className="category-count">
                    {expenseCount}{' '}
                    {expenseCount === 1 ? 'expense' : 'expenses'}
                  </span>

                  <span className="category-arrow">
                    <ArrowRight size={15} />
                  </span>
                </div>

                <h3>{category.name}</h3>

                <div className="category-card-bottom">
                  <span>Total recorded</span>
                  <strong>{money(categorySpend)}</strong>
                </div>

                <div className="category-progress">
                  <i style={{ width: `${progress}%` }} />
                </div>
              </article>
            )
          })}

          <button
            className="category-add-card"
            onClick={() => setShowForm(true)}
          >
            <span className="add-circle">
              <Plus size={19} />
            </span>

            <strong>Add another category</strong>
            <span>Build a system that works for you.</span>
          </button>
        </div>
      ) : (
        <div className="empty-state">
          <div className="empty-symbol">
            <Tag size={22} />
          </div>

          <strong>
            {safeCategories.length
              ? 'No categories found'
              : 'Start with a category'}
          </strong>

          <p>
            {safeCategories.length
              ? 'Try another search.'
              : 'Categories make your expense patterns easier to understand.'}
          </p>

          <button
            className="button button-primary"
            onClick={() => {
              if (safeCategories.length) {
                setSearch('')
              } else {
                setShowForm(true)
              }
            }}
          >
            <Plus size={16} />
            {safeCategories.length ? 'Clear search' : 'Create category'}
          </button>
        </div>
      )}

      {showForm && (
        <CategoryForm
          close={() => setShowForm(false)}
          save={save}
        />
      )}
    </>
  )
}
