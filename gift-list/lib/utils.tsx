export function getReadableDate(date: Date, useYear: boolean): string {

  // Get month abbreviation
  const monthNames = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
  const monthName = monthNames[date.getMonth()];

  // Get ordinal suffix for the day
  const getOrdinal = (n: number) => {
    if (n > 3 && n < 21) return 'th';
    switch (n % 10) {
      case 1: return 'st';
      case 2: return 'nd';
      case 3: return 'rd';
      default: return 'th';
    }
  };

  const day: number = date.getDate();
  let readableDate: string = `${day}${getOrdinal(day)} ${monthName}`;
  if (useYear) {
    const anniversary: number = calculateAnniversary(date);
    readableDate += ` (${anniversary}${getOrdinal(anniversary)})`;
  }

  return readableDate;
}

function calculateAnniversary(date: Date): number {
  const today: Date = new Date();
  let years: number = today.getFullYear() - date.getFullYear();

  const hasBirthdayPassedThisYear =
    today.getMonth() > date.getMonth() ||
    (today.getMonth() === date.getMonth() && today.getDate() >= date.getDate());

  if (!hasBirthdayPassedThisYear) {
    years--;
  }
  return years;
}
