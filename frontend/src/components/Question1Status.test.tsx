import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { Question1Status } from './Question1Status'

describe('Question1Status', () => {
  it('exibe status e quantidade na tabela', () => {
    render(<Question1Status rows={[{ status: 'EM_TRANSITO', quantidade: 42, percentual: 33.3 }]} />)
    expect(screen.getByRole('columnheader', { name: /Status/i })).toBeInTheDocument()
    expect(screen.getByText('EM TRANSITO')).toBeInTheDocument()
    expect(screen.getByText('42')).toBeInTheDocument()
  })
})
