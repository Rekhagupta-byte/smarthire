export default function Footer() {
  return (
    <footer className="mt-auto border-t border-slate-200 bg-white">
      <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-2 px-4 py-6 text-xs text-slate-500 sm:flex-row sm:px-6 lg:px-8">
        <p>&copy; {new Date().getFullYear()} SmartHire Recruitment &amp; Applicant Tracking System.</p>
        <p>Built with Java 21, Spring Boot 3, MySQL 8 &amp; React.</p>
      </div>
    </footer>
  );
}
