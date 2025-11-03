from flask import Flask, render_template, request, redirect, url_for, flash, jsonify
from flask_sqlalchemy import SQLAlchemy
from datetime import datetime, time
from werkzeug.security import generate_password_hash, check_password_hash
from flask_login import LoginManager, UserMixin, login_user, login_required, logout_user, current_user
from sqlalchemy.orm import validates

app = Flask(__name__)
app.config['SECRET_KEY'] = 'votre_cle_secrete_ici'
app.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///hopital.db'
app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False

db = SQLAlchemy(app)
login_manager = LoginManager()
login_manager.init_app(app)
login_manager.login_view = 'login'

# Modèles de l'hôpital
class Service(db.Model):
    """Représente un service médical de l'hôpital"""
    __tablename__ = 'services'
    
    id = db.Column(db.Integer, primary_key=True)
    nom = db.Column(db.String(100), nullable=False, unique=True)
    description = db.Column(db.Text)
    etage = db.Column(db.Integer)
    chef_service_id = db.Column(db.Integer, db.ForeignKey('medecins.id'))
    
    # Relations
    lits = db.relationship('Lit', backref='service', lazy=True)
    medecins = db.relationship('Medecin', backref='service', lazy=True)

class Lit(db.Model):
    """Représente un lit d'hôpital"""
    __tablename__ = 'lits'
    
    id = db.Column(db.Integer, primary_key=True)
    numero = db.Column(db.String(20), unique=True, nullable=False)
    type_lit = db.Column(db.String(50), nullable=False)  # Simple, double, soins intensifs, etc.
    statut = db.Column(db.String(20), default='libre')  # libre, occupé, en nettoyage, en maintenance
    service_id = db.Column(db.Integer, db.ForeignKey('services.id'), nullable=False)
    
    # Relations
    hospitalisations = db.relationship('Hospitalisation', backref='lit', lazy=True)

class Patient(db.Model):
    """Représente un patient de l'hôpital"""
    __tablename__ = 'patients'
    
    id = db.Column(db.Integer, primary_key=True)
    numero_dossier = db.Column(db.String(20), unique=True, nullable=False)
    nom = db.Column(db.String(100), nullable=False)
    prenom = db.Column(db.String(100), nullable=False)
    date_naissance = db.Column(db.Date, nullable=False)
    genre = db.Column(db.String(10), nullable=False)
    groupe_sanguin = db.Column(db.String(5))
    telephone = db.Column(db.String(20))
    email = db.Column(db.String(120))
    adresse = db.Column(db.Text)
    assurance_maladie = db.Column(db.String(50))
    personne_urgence = db.Column(db.String(100))
    telephone_urgence = db.Column(db.String(20))
    date_creation = db.Column(db.DateTime, default=datetime.utcnow)
    
    # Relations
    rendez_vous = db.relationship('RendezVous', backref='patient', lazy=True)
    hospitalisations = db.relationship('Hospitalisation', backref='patient', lazy=True)
    prescriptions = db.relationship('Ordonnance', backref='patient', lazy=True)

class Medecin(db.Model):
    """Représente un médecin de l'hôpital"""
    __tablename__ = 'medecins'
    
    id = db.Column(db.Integer, primary_key=True)
    numero_licence = db.Column(db.String(50), unique=True, nullable=False)
    nom = db.Column(db.String(100), nullable=False)
    prenom = db.Column(db.String(100), nullable=False)
    specialite = db.Column(db.String(100), nullable=False)
    telephone = db.Column(db.String(20), nullable=False)
    email = db.Column(db.String(120), unique=True, nullable=False)
    service_id = db.Column(db.Integer, db.ForeignKey('services.id'))
    statut = db.Column(db.String(20), default='actif')  # actif, en congé, inactif
    
    # Relations
    rendez_vous = db.relationship('RendezVous', backref='medecin', lazy=True)
    ordonnances = db.relationship('Ordonnance', backref='medecin', lazy=True)
    hospitalisations = db.relationship('Hospitalisation', backref='medecin', lazy=True)
    
    # Relation avec le service dirigé (si chef de service)
    service_dirige = db.relationship('Service', backref='chef_service', uselist=False, foreign_keys=[Service.chef_service_id])

class RendezVous(db.Model):
    """Représente un rendez-vous médical"""
    __tablename__ = 'rendez_vous'
    
    id = db.Column(db.Integer, primary_key=True)
    patient_id = db.Column(db.Integer, db.ForeignKey('patients.id'), nullable=False)
    medecin_id = db.Column(db.Integer, db.ForeignKey('medecins.id'), nullable=False)
    date_heure = db.Column(db.DateTime, nullable=False)
    duree = db.Column(db.Integer, default=30)  # en minutes
    motif = db.Column(db.Text)
    statut = db.Column(db.String(20), default='planifie')  # planifié, confirmé, annulé, terminé
    notes = db.Column(db.Text)
    date_creation = db.Column(db.DateTime, default=datetime.utcnow)

class Hospitalisation(db.Model):
    """Représente une hospitalisation d'un patient"""
    __tablename__ = 'hospitalisations'
    
    id = db.Column(db.Integer, primary_key=True)
    patient_id = db.Column(db.Integer, db.ForeignKey('patients.id'), nullable=False)
    medecin_id = db.Column(db.Integer, db.ForeignKey('medecins.id'), nullable=False)
    lit_id = db.Column(db.Integer, db.ForeignKey('lits.id'), nullable=False)
    date_admission = db.Column(db.DateTime, nullable=False, default=datetime.utcnow)
    date_sortie = db.Column(db.DateTime)
    motif = db.Column(db.Text, nullable=False)
    diagnostic = db.Column(db.Text)
    traitement = db.Column(db.Text)
    statut = db.Column(db.String(20), default='en_cours')  # en_cours, sorti, transfert
    notes = db.Column(db.Text)

class Ordonnance(db.Model):
    """Représente une ordonnance médicale"""
    __tablename__ = 'ordonnances'
    
    id = db.Column(db.Integer, primary_key=True)
    patient_id = db.Column(db.Integer, db.ForeignKey('patients.id'), nullable=False)
    medecin_id = db.Column(db.Integer, db.ForeignKey('medecins.id'), nullable=False)
    date_prescription = db.Column(db.DateTime, nullable=False, default=datetime.utcnow)
    date_debut = db.Column(db.Date, nullable=False)
    date_fin = db.Column(db.Date)
    medicaments = db.Column(db.Text, nullable=False)  # JSON des médicaments et posologies
    instructions = db.Column(db.Text)
    statut = db.Column(db.String(20), default='active')  # active, expirée, annulée

class Utilisateur(UserMixin, db.Model):
    """Représente un utilisateur du système (personnel de l'hôpital)"""
    __tablename__ = 'utilisateurs'
    
    id = db.Column(db.Integer, primary_key=True)
    identifiant = db.Column(db.String(50), unique=True, nullable=False)
    mot_de_passe = db.Column(db.String(100), nullable=False)
    email = db.Column(db.String(120), unique=True, nullable=False)
    role = db.Column(db.String(20), nullable=False)  # admin, medecin, infirmier, secretaire, etc.
    est_actif = db.Column(db.Boolean, default=True)
    derniere_connexion = db.Column(db.DateTime)
    date_creation = db.Column(db.DateTime, default=datetime.utcnow)
    
    # Lien avec le médecin si l'utilisateur est un médecin
    medecin_id = db.Column(db.Integer, db.ForeignKey('medecins.id'))
    medecin = db.relationship('Medecin', backref='compte_utilisateur', uselist=False)
    
    def set_password(self, password):
        self.mot_de_passe = generate_password_hash(password)
        
    def check_password(self, password):
        return check_password_hash(self.mot_de_passe, password)

@login_manager.user_loader
def load_user(user_id):
    return Utilisateur.query.get(int(user_id))

# Routes principales
@app.route('/')
@login_required
def index():
    # Statistiques pour le tableau de bord
    stats = {
        'patients': Patient.query.count(),
        'medecins': Medecin.query.count(),
        'lits_disponibles': Lit.query.filter_by(statut='libre').count(),
        'rdv_aujourdhui': RendezVous.query.filter(
            db.func.date(RendezVous.date_heure) == datetime.today().date()
        ).count()
    }
    
    # Rendez-vous à venir
    rdv_a_venir = RendezVous.query.filter(
        RendezVous.date_heure >= datetime.now()
    ).order_by(RendezVous.date_heure).limit(5).all()
    
    # Hospitalisations en cours
    hospitalisations = Hospitalisation.query.filter_by(
        statut='en_cours'
    ).order_by(Hospitalisation.date_admission.desc()).limit(5).all()
    
    return render_template('dashboard.html', 
                         stats=stats, 
                         rdv_a_venir=rdv_a_venir,
                         hospitalisations=hospitalisations)

# Routes pour les patients
@app.route('/patients')
@login_required
def patients():
    search = request.args.get('search', '')
    if search:
        patients = Patient.query.filter(
            (Patient.nom.ilike(f'%{search}%')) | 
            (Patient.prenom.ilike(f'%{search}%')) |
            (Patient.numero_dossier.ilike(f'%{search}%'))
        ).order_by(Patient.nom, Patient.prenom).all()
    else:
        patients = Patient.query.order_by(Patient.nom, Patient.prenom).all()
    
    return render_template('patients/liste.html', patients=patients, search=search)

@app.route('/patients/ajouter', methods=['GET', 'POST'])
@login_required
def ajouter_patient():
    if request.method == 'POST':
        # Générer un numéro de dossier unique
        dernier_patient = Patient.query.order_by(Patient.id.desc()).first()
        nouveau_numero = f"PAT{datetime.now().strftime('%Y%m')}-{dernier_patient.id + 1 if dernier_patient else 1:04d}"
        
        patient = Patient(
            numero_dossier=nouveau_numero,
            nom=request.form['nom'].strip(),
            prenom=request.form['prenom'].strip(),
            date_naissance=datetime.strptime(request.form['date_naissance'], '%Y-%m-%d').date(),
            genre=request.form['genre'],
            groupe_sanguin=request.form.get('groupe_sanguin') or None,
            telephone=request.form.get('telephone'),
            email=request.form.get('email'),
            adresse=request.form.get('adresse'),
            assurance_maladie=request.form.get('assurance_maladie'),
            personne_urgence=request.form.get('personne_urgence'),
            telephone_urgence=request.form.get('telephone_urgence')
        )
        
        db.session.add(patient)
        db.session.commit()
        
        flash('Patient enregistré avec succès!', 'success')
        return redirect(url_for('details_patient', id=patient.id))
    
    return render_template('patients/ajouter.html')

@app.route('/patients/<int:id>')
@login_required
def details_patient(id):
    patient = Patient.query.get_or_404(id)
    return render_template('patients/details.html', patient=patient)

# Routes pour les médecins
@app.route('/medecins')
@login_required
def medecins():
    medecins = Medecin.query.order_by(Medecin.nom, Medecin.prenom).all()
    return render_template('medecins/liste.html', medecins=medecins)

# Routes pour les rendez-vous
@app.route('/rendez-vous')
@login_required
def rendez_vous():
    date = request.args.get('date')
    medecin_id = request.args.get('medecin_id', type=int)
    
    query = RendezVous.query
    
    if date:
        try:
            date_obj = datetime.strptime(date, '%Y-%m-%d').date()
            query = query.filter(db.func.date(RendezVous.date_heure) == date_obj)
        except ValueError:
            flash('Format de date invalide', 'error')
    
    if medecin_id:
        query = query.filter_by(medecin_id=medecin_id)
    
    rdv = query.order_by(RendezVous.date_heure).all()
    medecins = Medecin.query.order_by(Medecin.nom).all()
    
    return render_template('rendez_vous/liste.html', 
                         rendez_vous=rdv, 
                         medecins=medecins,
                         selected_date=date,
                         selected_medecin=medecin_id)

# Routes pour les hospitalisations
@app.route('/hospitalisations')
@login_required
def hospitalisations():
    statut = request.args.get('statut', 'en_cours')
    service_id = request.args.get('service_id', type=int)
    
    query = Hospitalisation.query
    
    if statut:
        query = query.filter_by(statut=statut)
    
    if service_id:
        query = query.join(Lit).filter(Lit.service_id == service_id)
    
    hospitalisations = query.order_by(Hospitalisation.date_admission.desc()).all()
    services = Service.query.all()
    
    return render_template('hospitalisations/liste.html',
                         hospitalisations=hospitalisations,
                         services=services,
                         statut_courant=statut,
                         service_courant=service_id)

# Routes similaires pour les médecins et les rendez-vous

if __name__ == '__main__':
    with app.app_context():
        db.create_all()
    app.run(debug=True)
