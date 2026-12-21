import { Route, Routes } from 'react-router'
import DiagnosisPage from './pages/DiagnosisPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import MemberPage from './pages/MemberPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import TopPage from './pages/TopPage.jsx'

// App.jsx には「どの URL でどの画面を表示するか」だけを書く
export default function App() {
  return (
    <Routes>
      <Route path="/" element={<TopPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/diagnosis/simple" element={<DiagnosisPage key="simple" mode="simple" />} />
      <Route path="/diagnosis/detail" element={<DiagnosisPage key="detail" mode="detail" />} />
      <Route path="/member" element={<MemberPage />} />
    </Routes>
  )
}
