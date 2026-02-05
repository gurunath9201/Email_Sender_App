import { Toaster } from 'react-hot-toast';
import './App.css'
import EmailSender from './components/EmailSender'

function App() {

  return (
    <>
      <EmailSender></EmailSender>
      <Toaster></Toaster>
    </>
  )
}

export default App;
