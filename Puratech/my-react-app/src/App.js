import React, { useState, useEffect } from "react";
import { BrowserRouter as Router, Routes, Route, Link } from "react-router-dom";
import AOS from "aos";
import "aos/dist/aos.css";
import "./App.css";
import logo from "./assets/PuratechLogo_1.png";
import { FaBars } from "react-icons/fa"; 

const Home = () => (
  <section className="about" data-aos="fade-left">

    <p> Welcome to Puratech Solutions </p>
    </section>
);


const About = () => (
  <section className="about" data-aos="fade-left">
    <h1>About Us</h1>
    <p>
      Puratech is a technology company dedicated to delivering top-notch software services worldwide.
    </p>
  </section>
);

const ContactUs = () => {
  const [formData, setFormData] = useState({ name: "", email: "", message: "" });
  const [submitted, setSubmitted] = useState(false);
  const [errors, setErrors] = useState({});

  const validate = () => {
    const errors = {};
    if (!formData.name.trim()) errors.name = "Name is required";
    if (!formData.email.trim()) {
      errors.email = "Email is required";
    } else if (!/\S+@\S+\.\S+/.test(formData.email)) {
      errors.email = "Email is invalid";
    }
    if (!formData.message.trim()) errors.message = "Message is required";
    return errors;
  };

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
    setErrors({ ...errors, [e.target.name]: null });
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const validationErrors = validate();
    if (Object.keys(validationErrors).length === 0) {
      setSubmitted(true);
      setFormData({ name: "", email: "", message: "" });
    } else {
      setErrors(validationErrors);
      setSubmitted(false);
    }
  };

  return (
    <section className="page" data-aos="fade-right">
      <h1>Contact Us</h1>
      {submitted && <p className="success-message">Thank you for contacting us. We will get back to you shortly.</p>}
      <form onSubmit={handleSubmit} noValidate className="form-container">
        <div className="form-group">
          <label htmlFor="name">Name:</label><br />
          <input type="text" name="name" id="name" value={formData.name} onChange={handleChange} className={errors.name ? "input-error" : ""} />
          {errors.name && <span className="error-message">{errors.name}</span>}
        </div>
        <div className="form-group">
          <label htmlFor="email">Email:</label><br />
          <input type="email" name="email" id="email" value={formData.email} onChange={handleChange} className={errors.email ? "input-error" : ""} />
          {errors.email && <span className="error-message">{errors.email}</span>}
        </div>
        <div className="form-group">
          <label htmlFor="message">Message:</label><br />
          <textarea name="message" id="message" rows="5" value={formData.message} onChange={handleChange} className={errors.message ? "input-error" : ""}></textarea>
          {errors.message && <span className="error-message">{errors.message}</span>}
        </div>
        <button type="submit" className="btn">Send Message</button>
      </form>
    </section>
  );
};

const Career = () => {
  const [formData, setFormData] = useState({ name: "", email: "", resume: null });
  const [submitted, setSubmitted] = useState(false);
  const [errors, setErrors] = useState({});

  const validate = () => {
    const errors = {};
    if (!formData.name.trim()) errors.name = "Name is required";
    if (!formData.email.trim()) {
      errors.email = "Email is required";
    } else if (!/\S+@\S+\.\S+/.test(formData.email)) {
      errors.email = "Email is invalid";
    }
    if (!formData.resume) errors.resume = "Resume file is required";
    return errors;
  };

  const handleChange = (e) => {
    if (e.target.name === "resume") {
      setFormData({ ...formData, resume: e.target.files[0] });
      setErrors({ ...errors, resume: null });
    } else {
      setFormData({ ...formData, [e.target.name]: e.target.value });
      setErrors({ ...errors, [e.target.name]: null });
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const validationErrors = validate();
    if (Object.keys(validationErrors).length === 0) {
      setSubmitted(true);
      setFormData({ name: "", email: "", resume: null });
      e.target.reset();
    } else {
      setErrors(validationErrors);
      setSubmitted(false);
    }
  };

  return (
    <section className="page" data-aos="fade-up">
      <h1>Careers</h1>
      {submitted && <p className="success-message">Thank you for applying! We will review your resume and contact you soon.</p>}
      <form onSubmit={handleSubmit} noValidate className="form-container">
        <div className="form-group">
          <label htmlFor="name">Full Name:</label><br />
          <input type="text" name="name" id="name" value={formData.name} onChange={handleChange} className={errors.name ? "input-error" : ""} />
          {errors.name && <span className="error-message">{errors.name}</span>}
        </div>
        <div className="form-group">
          <label htmlFor="email">Email:</label><br />
          <input type="email" name="email" id="email" value={formData.email} onChange={handleChange} className={errors.email ? "input-error" : ""} />
          {errors.email && <span className="error-message">{errors.email}</span>}
        </div>
        <div className="form-group">
          <label htmlFor="resume">Upload Resume (PDF/DOC):</label><br />
          <input type="file" name="resume" id="resume" accept=".pdf,.doc,.docx" onChange={handleChange} />
          {errors.resume && <span className="error-message">{errors.resume}</span>}
        </div>
        <button type="submit" className="btn">Submit Application</button>
      </form>
    </section>
  );
};

function App() {
  const [screenshotAlert, setScreenshotAlert] = useState(false);
  const [isMenuOpen, setIsMenuOpen] = useState(false); // State for hamburger

  useEffect(() => {
    AOS.init({ duration: 1000, once: true });

    const handleContextMenu = (e) => e.preventDefault();
    const handleKeyUp = (e) => {
      if (e.key === "PrintScreen") {
        setScreenshotAlert(true);
        setTimeout(() => setScreenshotAlert(false), 3000);
      }
    };

    document.addEventListener("contextmenu", handleContextMenu);
    document.addEventListener("keyup", handleKeyUp);

    return () => {
      document.removeEventListener("contextmenu", handleContextMenu);
      document.removeEventListener("keyup", handleKeyUp);
    };
  }, []);

  return (
    <Router>
      <nav className="navbar">
        <img src={logo} alt="Puratech Logo" className="logo" />

        <div className="nav-links desktop-only">
          <Link to="/" className="nav-link">Home</Link>
          <Link to="/about" className="nav-link">About</Link>
          <Link to="/contact" className="nav-link">Contact Us</Link>
          <Link to="/career" className="nav-link">Career</Link>
        </div>

        <div className="mobile-only hamburger-menu" onClick={() => setIsMenuOpen(!isMenuOpen)}>
          <FaBars size={24} color="#fff" />
        </div>

        {isMenuOpen && (
          <div className="mobile-nav-dropdown">
            <Link to="/" className="nav-link" onClick={()=> setIsMenuOpen(false)}>Home</Link>
            <Link to="/about" className="nav-link" onClick={() => setIsMenuOpen(false)}>About</Link>
            <Link to="/contact" className="nav-link" onClick={() => setIsMenuOpen(false)}>Contact Us</Link>
            <Link to="/career" className="nav-link" onClick={() => setIsMenuOpen(false)}>Career</Link>
          </div>
        )}
      </nav>

      <main className="main-content" style={{ position: "relative" }}>
        {screenshotAlert && (
          <div className="alert-popup">
            Screenshots are not allowed on this page!
          </div>
        )}

        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/about" element={<About />} />
          <Route path="/contact" element={<ContactUs />} />
          <Route path="/career" element={<Career />} />
        </Routes>
      </main>
    </Router>
  );
}

export default App;