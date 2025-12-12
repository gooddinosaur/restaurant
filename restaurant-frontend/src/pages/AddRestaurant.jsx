import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/axios'

export default function AddRestaurant() {
    const [name, setName] = useState('')
    const [location, setLocation] = useState('')
    const [rating, setRating] = useState('')
    const navigate = useNavigate()

    async function handleSubmit(e) {
        e.preventDefault()
        try {
            await api.post('/api/restaurants', {
                name,
                location,
                rating: parseFloat(rating)
            })
            alert("Successfully added restaurant")
            navigate('/restaurant')
        } catch (error) {
            console.error(error)
            alert("An error occurred while adding the restaurant")
        }
    }

    return (
        <div style={{ padding: '2rem' }}>
            <h1>Add New Restaurant</h1>
            <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: '400px' }}>
                
                <input 
                    type="text" 
                    placeholder="Restaurant Name" 
                    value={name} 
                    onChange={e => setName(e.target.value)} 
                    required 
                />

                <input 
                    type="text" 
                    placeholder="Location" 
                    value={location} 
                    onChange={e => setLocation(e.target.value)} 
                    required 
                />

                <input 
                    type="number" 
                    step="0.1" 
                    placeholder="Rating (0-5)" 
                    value={rating} 
                    onChange={e => setRating(e.target.value)} 
                    required 
                />

                <button type="submit">Create Restaurant</button>
            </form>
        </div>
    )
}