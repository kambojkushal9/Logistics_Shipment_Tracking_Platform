import { createSlice, createAsyncThunk } from '@reduxjs/toolkit'
import api from '../api/axios'

export const fetchAlerts = createAsyncThunk(
    'alerts/fetchAll',
    async ({ page = 0, size = 20 } = {}, { rejectWithValue }) => {
        try {
            const response = await api.get(`/alerts?page=${page}&size=${size}`)
            return response.data
        } catch (error) {
            return rejectWithValue(error.response?.data?.message || 'Failed to fetch alerts')
        }
    }
)

export const resolveAlert = createAsyncThunk(
    'alerts/resolve',
    async (alertId, { rejectWithValue }) => {
        try {
            const response = await api.patch(`/alerts/${alertId}/resolve`)
            return response.data
        } catch (error) {
            return rejectWithValue(error.response?.data?.message || 'Failed to resolve alert')
        }
    }
)

const alertSlice = createSlice({
    name: 'alerts',
    initialState: {
        list: [],
        pagination: { totalPages: 0, totalElements: 0, number: 0 },
        loading: false,
        error: null,
    },
    reducers: {},
    extraReducers: (builder) => {
        builder
            .addCase(fetchAlerts.pending, (state) => { state.loading = true })
            .addCase(fetchAlerts.fulfilled, (state, action) => {
                state.loading = false
                state.list = action.payload.content
                state.pagination = {
                    totalPages: action.payload.totalPages,
                    totalElements: action.payload.totalElements,
                    number: action.payload.number,
                }
            })
            .addCase(fetchAlerts.rejected, (state, action) => {
                state.loading = false
                state.error = action.payload
            })
            .addCase(resolveAlert.fulfilled, (state, action) => {
                const idx = state.list.findIndex((a) => a.id === action.payload.id)
                if (idx !== -1) state.list[idx] = action.payload
            })
    },
})

export default alertSlice.reducer
