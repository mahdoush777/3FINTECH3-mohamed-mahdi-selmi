// Configuration de Jenkins, executee a chaque demarrage (dossier init.groovy.d).
// Aucun mot de passe ni jeton ici : ceux de SonarQube et Docker Hub se saisissent dans Jenkins.
import com.cloudbees.plugins.credentials.CredentialsScope
import com.cloudbees.plugins.credentials.SystemCredentialsProvider
import com.cloudbees.plugins.credentials.domains.Domain
import hudson.plugins.git.BranchSpec
import hudson.plugins.git.GitSCM
import hudson.plugins.sonar.SonarGlobalConfiguration
import hudson.plugins.sonar.SonarInstallation
import hudson.plugins.sonar.model.TriggersConfig
import hudson.util.Secret
import java.security.SecureRandom
import jenkins.model.Jenkins
import jenkins.model.JenkinsLocationConfiguration
import org.jenkinsci.plugins.plaincredentials.impl.StringCredentialsImpl
import org.jenkinsci.plugins.workflow.cps.CpsScmFlowDefinition
import org.jenkinsci.plugins.workflow.job.WorkflowJob

def jenkins = Jenkins.get()
def log = { println "[projet-devops] ${it}" }

// 1. Adresse publique de Jenkins (liens dans les rapports)
def adresse = JenkinsLocationConfiguration.get()
if (adresse.url != 'http://192.168.33.10:8080/') {
    adresse.url = 'http://192.168.33.10:8080/'
    adresse.save()
}

// 2. Serveur SonarQube, utilise par withSonarQubeEnv('sonarqube') dans le Jenkinsfile
def sonar = jenkins.getDescriptorByType(SonarGlobalConfiguration)
if (!sonar.installations.any { it.name == 'sonarqube' }) {
    sonar.setInstallations(*sonar.installations, new SonarInstallation(
            'sonarqube', 'http://192.168.33.10:9000', 'sonarqube-token',
            (Secret) null, null, null, null, null, new TriggersConfig()))
    sonar.save()
    log 'serveur SonarQube declare'
}

// 3. Mots de passe MySQL : tires au hasard une seule fois et gardes chiffres par Jenkins
def coffre = SystemCredentialsProvider.instance
['mysql-root-password': 'MySQL : mot de passe root',
 'mysql-password'     : 'MySQL : mot de passe de l\'application'].each { id, description ->
    if (!coffre.credentials.any { it.hasProperty('id') && it.id == id }) {
        def octets = new byte[24]
        new SecureRandom().nextBytes(octets)
        coffre.store.addCredentials(Domain.global(), new StringCredentialsImpl(
                CredentialsScope.GLOBAL, id, description, Secret.fromString(octets.encodeHex().toString())))
        log "identifiant ${id} cree"
    }
}

// 4. Pipeline : cree, ou mis a jour si l'adresse change, depuis /etc/devops/depot-git
def fichier = new File('/etc/devops/depot-git')
if (fichier.exists()) {
    def url = fichier.text.trim()
    def tache = jenkins.getItem('gestion-projets') ?: jenkins.createProject(WorkflowJob, 'gestion-projets')
    def actuelle = tache.definition instanceof CpsScmFlowDefinition ?
            tache.definition.scm.userRemoteConfigs[0].url : null
    if (actuelle != url) {
        def git = new GitSCM(GitSCM.createRepoList(url, null), [new BranchSpec('*/main')], null, null, [])
        tache.definition = new CpsScmFlowDefinition(git, 'Jenkinsfile')
        tache.save()
        log "pipeline gestion-projets relie a ${url}"
    }
}
log 'configuration terminee'
