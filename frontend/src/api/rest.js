
/** POST /api/login → returns the token, or throws an error with a readable message */
export async function login(password) {
  const res = await fetch('/api/login', {
    method: 'POST',
    body: JSON.stringify({ password }),
  })
  if (res.status === 401) throw new Error('Mot de passe incorrect')
  if (!res.ok) throw new Error(`Erreur serveur (${res.status})`)
  const { token } = await res.json()
  return token
}

/** POST /api/session/start or /stop, with the token */
async function sessionCommand(action, token) {
  const res = await fetch(`/api/session/${action}`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${token}` },
  })
  if (res.status === 401) throw new Error('Session expirée, reconnecte-toi')
  if (!res.ok) throw new Error(`Erreur serveur (${res.status})`)
}

export const startSession = (token) => sessionCommand('start', token)
export const stopSession  = (token) => sessionCommand('stop', token)

/** GET /api/roasts → list of the last roasts */
export async function getRoasts() {
  const res = await fetch('/api/roasts')
  if (!res.ok) throw new Error(`Erreur serveur (${res.status})`)
  return res.json()
}