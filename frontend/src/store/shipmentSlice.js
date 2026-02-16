import { createSlice, createAsyncThunk } from '@reduxjs/toolkit'
import api from '../api/axios'

export const fetchShipments = createAsyncThunk(
    'shipments/fetchAll',
    async ({ page = 0, size = 20, status, companyId } = {}, { rejectWithValue }) => {
        try {
            const params = new URLSearchParams({ page, size })
            if (status) params.append('status', status)
            if (companyId) params.append('companyId', companyId)
            const response = await api.get(`/shipments?${params}`)
            return response.data
        } catch (error) {
            return rejectWithValue(error.response?.data?.message || 'Failed to fetch shipments')
        }
    }
)

export const fetchShipmentById = createAsyncThunk(
    'shipments/fetchById',
    async (id, { rejectWithValue }) => {
        try {
            const response = await api.get(`/shipments/${id}`)
            return response.data
        } catch (error) {
            return rejectWithValue(error.response?.data?.message || 'Failed to fetch shipment')
        }
    }
)

export const createShipment = createAsyncThunk(
    'shipments/create',
    async (shipmentData, { rejectWithValue }) => {
        try {
            const response = await api.post('/shipments', shipmentData)
            return response.data
        } catch (error) {
            return rejectWithValue(error.response?.data?.message || 'Failed to create shipment')
        }
    }
)

export const updateShipmentStatus = createAsyncThunk(
    'shipments/updateStatus',
    async ({ id, statusData }, { rejectWithValue }) => {
        try {
            const response = await api.patch(`/shipments/${id}/status`, statusData)
            return response.data
        } catch (error) {
            return rejectWithValue(error.response?.data?.message || 'Failed to update status')
        }
    }
)

export const fetchTrackingHistory = createAsyncThunk(
    'shipments/fetchTracking',
    async (shipmentId, { rejectWithValue }) => {
        try {
            const response = await api.get(`/tracking/${shipmentId}`)
            return response.data
        } catch (error) {
            return rejectWithValue(error.response?.data?.message || 'Failed to fetch tracking')
        }
    }
)

const shipmentSlice = createSlice({
    name: 'shipments',
    initialState: {
        list: [],
        currentShipment: null,
        trackingHistory: [],
        pagination: { totalPages: 0, totalElements: 0, number: 0 },
        loading: false,
        error: null,
    },
    reducers: {
        clearCurrentShipment: (state) => { state.currentShipment = null; state.trackingHistory = [] },
    },
    extraReducers: (builder) => {
        builder
            .addCase(fetchShipments.pending, (state) => { state.loading = true })
            .addCase(fetchShipments.fulfilled, (state, action) => {
                state.loading = false
                state.list = action.payload.content
                state.pagination = {
                    totalPages: action.payload.totalPages,
                    totalElements: action.payload.totalElements,
                    number: action.payload.number,
                }
            })
            .addCase(fetchShipments.rejected, (state, action) => {
                state.loading = false
                state.error = action.payload
            })
            .addCase(fetchShipmentById.fulfilled, (state, action) => {
                state.currentShipment = action.payload
            })
            .addCase(createShipment.fulfilled, (state, action) => {
                state.list.unshift(action.payload)
            })
            .addCase(updateShipmentStatus.fulfilled, (state, action) => {
                state.currentShipment = action.payload
                const idx = state.list.findIndex((s) => s.id === action.payload.id)
                if (idx !== -1) state.list[idx] = action.payload
            })
            .addCase(fetchTrackingHistory.fulfilled, (state, action) => {
                state.trackingHistory = action.payload
            })
    },
})

export const { clearCurrentShipment } = shipmentSlice.actions
export default shipmentSlice.reducer
