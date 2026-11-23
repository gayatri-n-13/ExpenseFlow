
import { useCallback, useEffect, useState } from 'react'

import { useAuth } from '../context/AuthContext'
import { categoryService } from '../services/categoryService'
import { expenseService } from '../services/expenseService'
import { messageFromError } from '../services/api'

// Normalize common Spring Boot response formats.
function extractArray(response) {
  const data = response?.data ?? response

  if (Array.isArray(data)) {
    return data
  }

  if (Array.isArray(data?.content)) {
    return data.content
  }

  if (Array.isArray(data?.data)) {
    return data.data
  }

  if (Array.isArray(data?.categories)) {
    return data.categories
  }

  if (Array.isArray(data?.expenses)) {
    return data.expenses
  }

  return []
}

export default function useWorkspaceData() {
  const { user } = useAuth()

  const [expenses, setExpenses] = useState([])
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const refresh = useCallback(async () => {
    if (!user?.userId) {
      setExpenses([])
      setCategories([])
      setLoading(false)
      return
    }

    setLoading(true)
    setError('')

    try {
      const [expenseResponse, categoryResponse] = await Promise.all([
        expenseService.listForUser(user.userId),
        categoryService.list()
      ])

      setExpenses(extractArray(expenseResponse))
      setCategories(extractArray(categoryResponse))

    } catch (err) {
      setError(messageFromError(err))
    } finally {
      setLoading(false)
    }
  }, [user?.userId])

  useEffect(() => {
    refresh()
  }, [refresh])

  return {
    expenses,
    categories,
    setExpenses,
    setCategories,
    loading,
    error,
    refresh
  }
}
