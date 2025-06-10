import './index.css';
import React from 'react';
import ReactDOM from 'react-dom/client';
import Home from './components/Home.jsx';
import { BrowserRouter, Route, Routes} from 'react-router-dom';
import AuthProvider from "./components/Auth/AuthProvider.jsx";
import UserHome from './components/User/UserHome.jsx';
import UserMatch from './components/User/UserMatch.jsx';
import UserFields from './components/User/UserFields.jsx';
import UserTeams from './components/User/UserTeams.jsx';
import UserTournaments from './components/User/UserTournaments.jsx';
import ForgotPassword from './components/Auth/ForgotPassword.jsx';
import RecoverPassword from './components/Auth/RecoverPassword.jsx';
import { FieldsPanel } from './components/Admin/FieldsPanel.jsx';
import FieldBookings from './components/Admin/FieldBookings.jsx';
import {FieldForm} from './components/Admin/FieldForm.jsx'


const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(
  <AuthProvider>
    <React.StrictMode>
      <BrowserRouter>
        <Routes>
          <Route path='/' element={<Home />} />
          <Route path="/user/home" element={<UserHome />} />
          <Route path="/user/match" element={<UserMatch />} />
          <Route path="/user/fields" element={<UserFields />} />
          <Route path="/user/teams" element={<UserTeams />} />
          <Route path="/user/tournaments" element={<UserTournaments />} />
          <Route path="/forgotPassword" element={<ForgotPassword />} />
          <Route path="/recoverPassword" element={<RecoverPassword />} />
          <Route path="/admin/home" element={<FieldsPanel />}/>
          <Route path="/admin/fields/:fieldId/bookings" element={<FieldBookings />} />
          <Route path="/admin/fieldform" element={<FieldForm />}/>
          <Route path="/admin/editfieldform" element={<FieldForm isEditing={true} />}/>

        </Routes>
      </BrowserRouter>
    </React.StrictMode>
  </AuthProvider>
);